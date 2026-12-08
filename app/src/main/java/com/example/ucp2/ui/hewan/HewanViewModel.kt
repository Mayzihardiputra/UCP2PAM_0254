package com.example.ucp2.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.model.HewanRequest
import com.example.ucp2.data.model.StatusHewan
import com.example.ucp2.data.repository.HewanRepository
import com.example.ucp2.utils.Resource
import com.example.ucp2.utils.UiState
import com.example.ucp2.utils.todayIsoDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class StatusFilter(val label: String) {
    SEMUA("Semua"), TERSEDIA("Tersedia"), TERJUAL("Terjual")
}

/** Jumlah hewan per status untuk tabel ringkasan di dashboard. */
data class HewanSummary(
    val total: Int,
    val tersedia: Int,
    val terjual: Int
)

/** State form Tambah/Edit. Disimpan di ViewModel agar tidak hilang saat rotasi layar. */
data class HewanFormState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",           // YYYY-MM-DD atau kosong
    val harga: String = "",                  // String agar mudah diketik, dikonversi ke Int saat simpan
    val status: String = StatusHewan.TERSEDIA,
    val errors: Map<String, String> = emptyMap()
)

/**
 * ViewModel untuk fitur CRUDS hewan:
 * C = saveHewan (id null), R = loadHewan / loadDetail, U = saveHewan (id ada),
 * D = deleteHewan, S = search + filter (dilakukan di sisi aplikasi).
 */
class HewanViewModel(private val repository: HewanRepository) : ViewModel() {

    // ---------- READ (list) ----------
    private val _listState = MutableStateFlow<UiState<List<Hewan>>>(UiState.Idle)

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // ---------- SEARCH & FILTER ----------
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow(StatusFilter.SEMUA)
    val statusFilter: StateFlow<StatusFilter> = _statusFilter.asStateFlow()

    /**
     * List yang ditampilkan = hasil GET /hewan yang difilter berdasarkan query & status.
     * combine: setiap kali salah satu dari 3 flow berubah, hasil filter dihitung ulang.
     */
    val hewanListState: StateFlow<UiState<List<Hewan>>> =
        combine(_listState, _searchQuery, _statusFilter) { state, query, filter ->
            if (state is UiState.Success) {
                UiState.Success(state.data.filter { it.matches(query, filter) })
            } else state
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Idle)

    /**
     * Ringkasan untuk tabel di dashboard: dihitung dari SEMUA data (tidak terpengaruh search/filter).
     * null = data belum berhasil dimuat.
     */
    val summary: StateFlow<HewanSummary?> = _listState
        .map { state ->
            (state as? UiState.Success)?.data?.let { list ->
                HewanSummary(
                    total = list.size,
                    tersedia = list.count { it.status == StatusHewan.TERSEDIA },
                    terjual = list.count { it.status == StatusHewan.TERJUAL }
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // ---------- READ (detail) ----------
    private val _detailState = MutableStateFlow<UiState<Hewan>>(UiState.Idle)
    val detailState: StateFlow<UiState<Hewan>> = _detailState.asStateFlow()

    // ---------- FORM ----------
    private val _formState = MutableStateFlow(HewanFormState())
    val formState: StateFlow<HewanFormState> = _formState.asStateFlow()

    /** Hasil aksi Create / Update / Delete (pesan sukses atau error) */
    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    private var formLoadedForId: Int? = null

    fun loadHewan(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) _isRefreshing.value = true
            else if (_listState.value !is UiState.Success) _listState.value = UiState.Loading

            _listState.value = when (val result = repository.getAll()) {
                is Resource.Success -> UiState.Success(result.data)
                is Resource.Error -> UiState.Error(result.message)
            }
            _isRefreshing.value = false
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onStatusFilterChange(filter: StatusFilter) {
        _statusFilter.value = filter
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _detailState.value = UiState.Loading
            _detailState.value = when (val result = repository.getById(id)) {
                is Resource.Success -> UiState.Success(result.data)
                is Resource.Error -> UiState.Error(result.message)
            }
        }
    }

    /** Untuk mode Edit: ambil data lama lalu isi ke form (hanya sekali per id). */
    fun loadForEdit(id: Int) {
        if (formLoadedForId == id) return
        viewModelScope.launch {
            _detailState.value = UiState.Loading
            when (val result = repository.getById(id)) {
                is Resource.Success -> {
                    val h = result.data
                    _formState.value = HewanFormState(
                        nama = h.nama,
                        jenis = h.jenis,
                        tanggalLahir = h.tanggalLahir?.take(10).orEmpty(),
                        harga = h.harga.toString(),
                        status = h.status
                    )
                    formLoadedForId = id
                    _detailState.value = UiState.Success(h)
                }
                is Resource.Error -> _detailState.value = UiState.Error(result.message)
            }
        }
    }

    fun updateForm(newState: HewanFormState) {
        // hapus pesan error pada field yang sedang diubah
        val old = _formState.value
        val changed = buildSet {
            if (old.nama != newState.nama) add("nama")
            if (old.jenis != newState.jenis) add("jenis")
            if (old.harga != newState.harga) add("harga")
            if (old.tanggalLahir != newState.tanggalLahir) add("tanggal_lahir")
        }
        var errors = newState.errors - changed
        // validasi langsung saat mengetik: nama & jenis tidak boleh mengandung angka
        if ("nama" in changed) validateTeks(newState.nama, "Nama hewan")?.let { errors = errors + ("nama" to it) }
        if ("jenis" in changed) validateTeks(newState.jenis, "Jenis hewan")?.let { errors = errors + ("jenis" to it) }
        _formState.value = newState.copy(errors = errors)
    }

    /** id == null -> Tambah (POST), id != null -> Edit (PUT) */
    fun saveHewan(id: Int?) {
        val form = _formState.value
        val errors = validate(form)
        if (errors.isNotEmpty()) {
            _formState.value = form.copy(errors = errors)
            return
        }

        val request = HewanRequest(
            nama = form.nama.trim(),
            jenis = form.jenis.trim(),
            tanggalLahir = form.tanggalLahir.ifBlank { null },
            harga = form.harga.toInt(),
            status = form.status
        )

        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = if (id == null) repository.create(request) else repository.update(id, request)
            _actionState.value = when (result) {
                is Resource.Success -> UiState.Success(result.data)
                is Resource.Error -> UiState.Error(result.message)
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            _actionState.value = when (val result = repository.delete(id)) {
                is Resource.Success -> UiState.Success(result.data)
                is Resource.Error -> UiState.Error(result.message)
            }
        }
    }

    fun resetActionState() {
        _actionState.value = UiState.Idle
    }

    private fun validate(form: HewanFormState): Map<String, String> = buildMap {
        when {
            form.nama.isBlank() -> put("nama", "Nama hewan wajib diisi")
            else -> validateTeks(form.nama, "Nama hewan")?.let { put("nama", it) }
        }
        when {
            form.jenis.isBlank() -> put("jenis", "Jenis hewan wajib diisi")
            else -> validateTeks(form.jenis, "Jenis hewan")?.let { put("jenis", it) }
        }
        // Tanggal lahir opsional, tapi jika diisi tidak boleh melebihi hari ini.
        // Format YYYY-MM-DD bisa dibandingkan langsung sebagai String.
        if (form.tanggalLahir.isNotBlank() && form.tanggalLahir > todayIsoDate()) {
            put("tanggal_lahir", "Tanggal lahir tidak boleh melebihi hari ini")
        }
        val harga = form.harga.toIntOrNull()
        when {
            form.harga.isBlank() -> put("harga", "Harga wajib diisi")
            harga == null -> put("harga", "Harga harus berupa angka (maks. 2.147.483.647)")
            harga <= 0 -> put("harga", "Harga harus lebih dari 0")
        }
    }

    /** null = valid. Nama/jenis hewan tidak boleh mengandung angka. */
    private fun validateTeks(value: String, label: String): String? =
        if (value.any { it.isDigit() }) "$label tidak boleh mengandung angka" else null

    private fun Hewan.matches(query: String, filter: StatusFilter): Boolean {
        val q = query.trim()
        val matchQuery = q.isEmpty() ||
                nama.contains(q, ignoreCase = true) ||
                jenis.contains(q, ignoreCase = true)
        val matchStatus = when (filter) {
            StatusFilter.SEMUA -> true
            StatusFilter.TERSEDIA -> status == StatusHewan.TERSEDIA
            StatusFilter.TERJUAL -> status == StatusHewan.TERJUAL
        }
        return matchQuery && matchStatus
    }
}
