package com.example.ucp2.data.repository

import com.example.ucp2.data.local.SessionManager
import com.example.ucp2.data.model.AccountDto
import com.example.ucp2.data.model.LoginRequest
import com.example.ucp2.data.model.RegisterRequest
import com.example.ucp2.data.model.UpdateProfileRequest
import com.example.ucp2.data.model.UserDto
import com.example.ucp2.data.remote.ApiService
import com.example.ucp2.utils.Resource
import com.example.ucp2.utils.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository = satu-satunya pintu ViewModel ke sumber data (API + DataStore).
 * ViewModel tidak perlu tahu data datang dari Retrofit atau penyimpanan lokal.
 */
class AuthRepository(
    private val api: ApiService,
    private val session: SessionManager
) {
    val isLoggedIn: Flow<Boolean> = session.tokenFlow.map { !it.isNullOrBlank() }
    val username: Flow<String?> = session.usernameFlow

    suspend fun login(email: String, password: String): Resource<UserDto> {
        return when (val result = safeApiCall { api.login(LoginRequest(email, password)) }) {
            is Resource.Success -> {
                val token = result.data.token
                val user = result.data.user
                if (token.isNullOrBlank() || user == null) {
                    Resource.Error("Response login tidak valid.")
                } else {
                    // simpan token JWT agar dipakai AuthInterceptor di request berikutnya
                    session.saveSession(token, user.username)
                    Resource.Success(user)
                }
            }
            is Resource.Error -> result
        }
    }

    suspend fun register(username: String, email: String, password: String): Resource<AccountDto?> {
        return when (val result = safeApiCall { api.register(RegisterRequest(username, email, password)) }) {
            is Resource.Success -> Resource.Success(result.data.data)
            is Resource.Error -> result
        }
    }

    suspend fun getProfile(): Resource<AccountDto> =
        when (val r = safeApiCall { api.getProfile() }) {
            is Resource.Success -> r.data.data?.let { Resource.Success(it) }
                ?: Resource.Error("Profil tidak ditemukan", 404)
            is Resource.Error -> r
        }

    /** Ubah username, lalu simpan token & username baru ke DataStore. */
    suspend fun updateUsername(username: String): Resource<AccountDto> =
        when (val r = safeApiCall { api.updateProfile(UpdateProfileRequest(username)) }) {
            is Resource.Success -> {
                val account = r.data.data
                val token = r.data.token
                if (account == null || token.isNullOrBlank()) {
                    Resource.Error("Response update profil tidak valid.")
                } else {
                    session.saveSession(token, account.username)
                    Resource.Success(account)
                }
            }
            is Resource.Error -> r
        }

    suspend fun logout() = session.clearSession()
}
