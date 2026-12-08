package com.example.ucp2.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.repository.AuthRepository
import com.example.ucp2.utils.Resource
import com.example.ucp2.utils.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel untuk Login, Register, cek sesi, dan Logout.
 * Alur: Screen -> AuthViewModel -> AuthRepository -> Retrofit -> Backend
 * Hasilnya disimpan di StateFlow, lalu Screen otomatis recompose saat state berubah.
 */
class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    /** null = masih dicek (splash), true = ada token, false = belum login */
    val isLoggedIn: StateFlow<Boolean?> = repository.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val username: StateFlow<String?> = repository.username
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _loginState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val loginState: StateFlow<UiState<String>> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val registerState: StateFlow<UiState<String>> = _registerState.asStateFlow()

    /** Error per field (key: "username" / "email" / "password") */
    private val _fieldErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    val fieldErrors: StateFlow<Map<String, String>> = _fieldErrors.asStateFlow()

    fun login(email: String, password: String) {
        val errors = buildMap {
            if (email.isBlank()) put("email", "Email wajib diisi")
            else if (!isValidEmail(email)) put("email", "Format email salah")
            if (password.isBlank()) put("password", "Password wajib diisi")
        }
        _fieldErrors.value = errors
        if (errors.isNotEmpty()) return

        viewModelScope.launch {
            _loginState.value = UiState.Loading
            _loginState.value = when (val result = repository.login(email.trim(), password)) {
                is Resource.Success -> UiState.Success("Selamat datang, ${result.data.username}!")
                is Resource.Error -> UiState.Error(result.message)
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        // Validasi sama persis dengan express-validator di backend
        val errors = buildMap {
            when {
                username.isBlank() -> put("username", "Username wajib diisi")
                username.trim().length < 3 -> put("username", "Username minimal 3 karakter")
                username.trim().contains(Regex("\\s")) -> put("username", "Username tidak boleh mengandung spasi")
            }
            if (!isValidEmail(email)) put("email", "Format email salah")
            if (password.length < 8) put("password", "Password minimal 8 karakter")
        }
        _fieldErrors.value = errors
        if (errors.isNotEmpty()) return

        viewModelScope.launch {
            _registerState.value = UiState.Loading
            when (val result = repository.register(username.trim(), email.trim(), password)) {
                is Resource.Success -> {
                    _registerState.value = UiState.Success("Registrasi berhasil, silakan login")
                }
                is Resource.Error -> {
                    // tampilkan error validasi backend di bawah field yang bersangkutan
                    _fieldErrors.value = result.fieldErrors
                    _registerState.value = UiState.Error(result.message)
                }
            }
        }
    }

    fun clearFieldError(field: String) {
        if (_fieldErrors.value.containsKey(field)) _fieldErrors.value = _fieldErrors.value - field
    }

    fun resetState() {
        _loginState.value = UiState.Idle
        _registerState.value = UiState.Idle
    }

    /** Dipanggil saat aplikasi baru dijalankan: hapus sesi lama agar user wajib login ulang. */
    suspend fun clearOldSession() = repository.logout()

    /** Hapus token -> isLoggedIn jadi false -> NavGraph mengarahkan ke Login */
    fun logout() {
        viewModelScope.launch { repository.logout() }
    }

    private fun isValidEmail(email: String) = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
}
