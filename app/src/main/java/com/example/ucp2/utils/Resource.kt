package com.example.ucp2.utils

/**
 * Hasil dari Repository: sukses membawa data, gagal membawa pesan error yang sudah
 * "diterjemahkan" agar ramah untuk ditampilkan ke user.
 */
sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(
        val message: String,
        val code: Int? = null,                              // HTTP status code (null = tidak sampai server)
        val fieldErrors: Map<String, String> = emptyMap()   // error validasi per field: path -> msg
    ) : Resource<Nothing>()
}
