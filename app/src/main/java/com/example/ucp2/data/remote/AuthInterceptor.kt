package com.example.ucp2.data.remote

import com.example.ucp2.data.local.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor = "satpam" di sisi client. Setiap request yang keluar lewat OkHttp melewati sini.
 *
 * 1. Menambahkan header `Authorization: Bearer <token>` ke semua request (kecuali login/register),
 *    karena middleware JWT di backend menolak request /hewan & /auth/profile tanpa token (401).
 * 2. Jika backend membalas 401/403 (token tidak ada / tidak valid / kadaluarsa),
 *    sesi dihapus -> NavGraph mendeteksi token hilang -> user diarahkan ke Login (auto-logout).
 */
class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        // hanya login & register yang tidak butuh token (profile tetap butuh)
        val path = original.url.encodedPath
        val isAuthEndpoint = path.endsWith("/auth/login") || path.endsWith("/auth/register")

        // OkHttp berjalan di background thread, jadi runBlocking aman dipakai di sini
        val token = if (isAuthEndpoint) null else runBlocking { sessionManager.getToken() }

        val request = if (token.isNullOrBlank()) {
            original
        } else {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }

        val response = chain.proceed(request)

        if (!isAuthEndpoint && (response.code == 401 || response.code == 403)) {
            runBlocking { sessionManager.clearSession() }
        }
        return response
    }
}
