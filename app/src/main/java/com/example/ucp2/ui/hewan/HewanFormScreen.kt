package com.example.ucp2.ui.hewan

import android.widget.Toast
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.data.model.StatusHewan
import com.example.ucp2.di.ViewModelFactory
import com.example.ucp2.ui.components.ErrorView
import com.example.ucp2.ui.components.FormTextField
import com.example.ucp2.ui.components.LoadingView
import com.example.ucp2.utils.UiState
import com.example.ucp2.utils.formatTanggal
import com.example.ucp2.utils.isoDateToMillis
import com.example.ucp2.utils.millisToIsoDate
import com.example.ucp2.utils.todayIsoDate

/**
 * Satu form dipakai untuk 2 mode:
 * - hewanId == null -> Tambah (POST /hewan)
 * - hewanId != null -> Edit   (GET /hewan/{id} untuk isi awal, lalu PUT /hewan/{id})
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    hewanId: Int?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: HewanViewModel = viewModel(factory = ViewModelFactory.Factory)
) {
    val isEdit = hewanId != null
    val form by viewModel.formState.collectAsStateWithLifecycle()
    val actionState by viewModel.actionState.collectAsStateWithLifecycle()
    val detailState by viewModel.detailState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val isSaving = actionState is UiState.Loading

    LaunchedEffect(hewanId) { if (hewanId != null) viewModel.loadForEdit(hewanId) }

    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                viewModel.resetActionState()
                onSaved()
            }
            is UiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.resetActionState()
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Hewan" else "Tambah Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Mode edit: tunggu data lama selesai dimuat sebelum menampilkan form
            val editLoadState = if (isEdit) detailState else null
            when {
                editLoadState is UiState.Loading || editLoadState is UiState.Idle -> LoadingView()
                editLoadState is UiState.Error -> ErrorView(
                    editLoadState.message,
                    onRetry = { viewModel.loadForEdit(hewanId!!) }
                )
                else -> FormContent(
                    form = form,
                    isSaving = isSaving,
                    isEdit = isEdit,
                    onFormChange = viewModel::updateForm,
                    onSubmit = { viewModel.saveHewan(hewanId) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormContent(
    form: HewanFormState,
    isSaving: Boolean,
    isEdit: Boolean,
    onFormChange: (HewanFormState) -> Unit,
    onSubmit: () -> Unit
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        FormTextField(
            value = form.nama,
            onValueChange = { onFormChange(form.copy(nama = it)) },
            label = "Nama Hewan",
            leadingIcon = Icons.Default.Pets,
            error = form.errors["nama"],
            enabled = !isSaving
        )
        Spacer(Modifier.height(4.dp))
        FormTextField(
            value = form.jenis,
            onValueChange = { onFormChange(form.copy(jenis = it)) },
            label = "Jenis (mis. Sapi, Kambing, Ayam)",
            leadingIcon = Icons.Default.Category,
            error = form.errors["jenis"],
            enabled = !isSaving
        )
        Spacer(Modifier.height(4.dp))

        // Field tanggal: read-only, ketuk untuk membuka DatePicker
        val interactionSource = remember { MutableInteractionSource() }
        val currentIsSaving by rememberUpdatedState(isSaving)
        LaunchedEffect(interactionSource) {
            // buka DatePicker setiap kali field selesai di-tap
            interactionSource.interactions.collect { interaction ->
                if (interaction is PressInteraction.Release && !currentIsSaving) showDatePicker = true
            }
        }

        OutlinedTextField(
            value = if (form.tanggalLahir.isBlank()) "" else formatTanggal(form.tanggalLahir),
            onValueChange = {},
            readOnly = true,
            label = { Text("Tanggal Lahir (opsional)") },
            placeholder = { Text("Pilih tanggal") },
            leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
            trailingIcon = {
                if (form.tanggalLahir.isNotBlank()) {
                    IconButton(onClick = { onFormChange(form.copy(tanggalLahir = "")) }) {
                        Icon(Icons.Default.Clear, contentDescription = "Hapus tanggal")
                    }
                }
            },
            isError = form.errors["tanggal_lahir"] != null,
            supportingText = {
                Text(form.errors["tanggal_lahir"] ?: form.tanggalLahir.ifBlank { "Format dikirim: YYYY-MM-DD" })
            },
            interactionSource = interactionSource,
            enabled = !isSaving,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(4.dp))

        FormTextField(
            value = form.harga,
            // hanya izinkan angka, maksimal 10 digit
            onValueChange = { input ->
                val digits = input.filter { it.isDigit() }.take(10)
                onFormChange(form.copy(harga = digits))
            },
            label = "Harga",
            prefix = "Rp ",
            leadingIcon = Icons.Default.Payments,
            error = form.errors["harga"],
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
            enabled = !isSaving
        )
        Spacer(Modifier.height(8.dp))

        Text("Status", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(8.dp))
        val options = listOf(StatusHewan.TERSEDIA to "Tersedia", StatusHewan.TERJUAL to "Terjual")
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, (value, label) ->
                SegmentedButton(
                    selected = form.status == value,
                    onClick = { onFormChange(form.copy(status = value)) },
                    shape = SegmentedButtonDefaults.itemShape(index, options.size),
                    enabled = !isSaving
                ) { Text(label) }
            }
        }

        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onSubmit,
            enabled = !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (isSaving) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            } else {
                Text(if (isEdit) "Simpan Perubahan" else "Simpan")
            }
        }
    }

    if (showDatePicker) {
        val today = todayIsoDate()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = isoDateToMillis(form.tanggalLahir),
            // tanggal setelah hari ini tidak bisa dipilih (abu-abu di kalender)
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    millisToIsoDate(utcTimeMillis) <= today

                override fun isSelectableYear(year: Int): Boolean =
                    year <= today.take(4).toInt()
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        onFormChange(form.copy(tanggalLahir = millisToIsoDate(it)))
                    }
                    showDatePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
