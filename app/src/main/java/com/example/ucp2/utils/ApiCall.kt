package com.example.ucp2.utils

import com.example.ucp2.data.model.ErrorResponse
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Pembungkus semua pemanggilan API. Tidak ada exception yang lolos ke UI,
 * semuanya diubah menjadi Resource.Error dengan pesan yang jelas.
 */
suspend fun <T> safeApiCall(call: suspend () -> Response<T>): Resource<T> {
    return try {
        val response = call()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Resource.Success(body)
        } else {
            ErrorParser.parse(response.code(), response.errorBody()?.string())
        }
    } catch (e: CancellationException) {
        throw e // jangan "telan" pembatalan coroutine
    } catch (e: SocketTimeoutException) {
        Resource.Error("Koneksi timeout. Server terlalu lama merespons, coba lagi.")
    } catch (e: IOException) {
        Resource.Error("Tidak dapat terhubung ke server. Pastikan backend berjalan dan koneksi aktif.")
    } catch (e: JsonSyntaxException) {
        Resource.Error("Format data dari server tidak sesuai.")
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Terjadi kesalahan tidak terduga.")
    }
}

object ErrorParser {
    private val gson = Gson()

    /** Mengambil `message` atau `errors[].msg` dari errorBody backend. */
    fun parse(code: Int, rawBody: String?): Resource.Error {
        val error = try {
            gson.fromJson(rawBody, ErrorResponse::class.java)
        } catch (e: Exception) {
            null
        }

        // Error validasi express-validator: { errors: [{ msg, path }] }
        val fieldErrors = error?.errors
            ?.filter { it.path != null && it.msg != null }
            ?.associate { it.path!! to it.msg!! }
            .orEmpty()

        val backendMessage = when {
            fieldErrors.isNotEmpty() -> fieldErrors.values.joinToString("\n")
            !error?.message.isNullOrBlank() -> error?.message
            else -> null
        }

        val message = backendMessage ?: defaultMessage(code)
        val finalMessage = if (code == 401 || code == 403) {
            // khusus endpoint terproteksi: beri tahu user harus login ulang
            if (backendMessage != null && backendMessage.contains("token", ignoreCase = true)) {
                "$message. Silakan login kembali."
            } else message
        } else message

        return Resource.Error(finalMessage, code, fieldErrors)
    }

    private fun defaultMessage(code: Int): String = when (code) {
        400 -> "Data yang dikirim tidak valid."
        401 -> "Akses ditolak, silakan login kembali."
        403 -> "Sesi tidak valid atau kadaluarsa, silakan login kembali."
        404 -> "Data tidak ditemukan."
        in 500..599 -> "Terjadi kesalahan pada server ($code)."
        else -> "Terjadi kesalahan ($code)."
    }
}
