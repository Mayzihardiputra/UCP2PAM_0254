package com.example.ucp2.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2.TernakApp
import com.example.ucp2.ui.auth.AuthViewModel
import com.example.ucp2.ui.hewan.HewanViewModel
import com.example.ucp2.ui.profile.ProfileViewModel

/**
 * Factory untuk membuat ViewModel beserta dependency-nya (repository dari AppContainer).
 * Dipakai di Compose: viewModel(factory = ViewModelFactory.Factory)
 */
object ViewModelFactory {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { AuthViewModel(ternakApp().container.authRepository) }
        initializer { HewanViewModel(ternakApp().container.hewanRepository) }
        initializer { ProfileViewModel(ternakApp().container.authRepository) }
    }
}

private fun CreationExtras.ternakApp(): TernakApp = this[APPLICATION_KEY] as TernakApp
