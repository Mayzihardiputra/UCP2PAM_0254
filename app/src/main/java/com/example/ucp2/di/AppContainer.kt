package com.example.ucp2.di

import android.content.Context
import com.example.ucp2.data.local.SessionManager
import com.example.ucp2.data.remote.ApiService
import com.example.ucp2.data.remote.AuthInterceptor
import com.example.ucp2.data.remote.RetrofitClient
import com.example.ucp2.data.repository.AuthRepository
import com.example.ucp2.data.repository.HewanRepository

/**
 * Dependency Injection manual: semua objek dibuat SEKALI di sini lalu dibagikan.
 * Urutan: SessionManager -> AuthInterceptor -> ApiService -> Repository.
 */
class AppContainer(context: Context) {

    val sessionManager: SessionManager = SessionManager(context)

    private val apiService: ApiService by lazy {
        RetrofitClient.create(AuthInterceptor(sessionManager))
    }

    val authRepository: AuthRepository by lazy { AuthRepository(apiService, sessionManager) }

    val hewanRepository: HewanRepository by lazy { HewanRepository(apiService) }
}
