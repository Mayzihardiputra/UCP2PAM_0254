package com.example.ucp2.utils

/**
 * State yang diamati oleh layar Compose (lewat StateFlow di ViewModel).
 * UI cukup melakukan `when (state)` untuk menentukan apa yang ditampilkan.
 */
sealed class UiState<out T> {
    data object Idle : UiState<Nothing>()
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
