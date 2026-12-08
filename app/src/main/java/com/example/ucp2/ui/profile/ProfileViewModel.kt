package com.example.ucp2.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.model.AccountDto
import com.example.ucp2.data.repository.AuthRepository
import com.example.ucp2.utils.Resource
import com.example.ucp2.utils.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel halaman Profil.
 * R = loadProfile (GET /auth/profile), U = saveUsername (PUT /auth/profile)
 */
class ProfileViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _profileState = MutableStateFlow<UiState<AccountDto>>(UiState.Idle)
    val profileState: StateFlow<UiState<AccountDto>> = _profileState.asStateFlow()

    private val _usernameInput = MutableStateFlow("")
    val usernameInput: StateFlow<String> = _usernameInput.asStateFlow()

    private val _usernameError = MutableStateFlow<String?>(null)
    val usernameError: StateFlow<String?> = _usernameError.asStateFlow()

    /** Hasil simpan username (pesan sukses / error) */
    private val _saveState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val saveState: StateFlow<UiState<String>> = _saveState.asStateFlow()

    fun loadProfile() {
        viewModelScope.launch {
            _profileState.value = UiState.Loading
            when (val result = repository.getProfile()) {
                is Resource.Success -> {
                    _profileState.value = UiState.Success(result.data)
                    _usernameInput.value = result.data.username
                }
                is Resource.Error -> _profileState.value = UiState.Error(result.message)
            }
        }
    }

    fun onUsernameChange(value: String) {
        _usernameInput.value = value
        _usernameError.value = null
    }

    fun saveUsername() {
        val username = _usernameInput.value.trim()
        val current = (_profileState.value as? UiState.Success)?.data?.username

        // validasi sama dengan backend (express-validator)
        val error = when {
            username.isBlank() -> "Username wajib diisi"
            username.length < 3 -> "Username minimal 3 karakter"
            username.contains(Regex("\\s")) -> "Username tidak boleh mengandung spasi"
            username == current -> "Username tidak berubah"
            else -> null
        }
        _usernameError.value = error
        if (error != null) return

        viewModelScope.launch {
            _saveState.value = UiState.Loading
            when (val result = repository.updateUsername(username)) {
                is Resource.Success -> {
                    _profileState.value = UiState.Success(result.data)
                    _usernameInput.value = result.data.username
                    _saveState.value = UiState.Success("Nama akun berhasil diubah")
                }
                is Resource.Error -> {
                    val fieldError = result.fieldErrors["username"]
                        ?: result.message.takeIf { it.contains("Username", ignoreCase = true) }
                    if (fieldError != null) {
                        _usernameError.value = fieldError
                        _saveState.value = UiState.Idle
                    } else {
                        _saveState.value = UiState.Error(result.message)
                    }
                }
            }
        }
    }

    fun resetSaveState() {
        _saveState.value = UiState.Idle
    }
}
