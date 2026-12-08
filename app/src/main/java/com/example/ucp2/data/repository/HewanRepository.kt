package com.example.ucp2.data.repository

import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.model.HewanRequest
import com.example.ucp2.data.remote.ApiService
import com.example.ucp2.utils.Resource
import com.example.ucp2.utils.safeApiCall

/** CRUD data katalog hewan. Header token sudah ditangani AuthInterceptor. */
class HewanRepository(private val api: ApiService) {

    suspend fun getAll(): Resource<List<Hewan>> =
        when (val r = safeApiCall { api.getAllHewan() }) {
            is Resource.Success -> Resource.Success(r.data.data.orEmpty())
            is Resource.Error -> r
        }

    suspend fun getById(id: Int): Resource<Hewan> =
        when (val r = safeApiCall { api.getHewanById(id) }) {
            is Resource.Success -> r.data.data?.let { Resource.Success(it) }
                ?: Resource.Error("Hewan tidak ditemukan", 404)
            is Resource.Error -> r
        }

    /** Mengembalikan pesan sukses dari backend untuk ditampilkan ke user. */
    suspend fun create(request: HewanRequest): Resource<String> =
        when (val r = safeApiCall { api.createHewan(request) }) {
            is Resource.Success -> Resource.Success(r.data.message ?: "Data berhasil ditambahkan")
            is Resource.Error -> r
        }

    suspend fun update(id: Int, request: HewanRequest): Resource<String> =
        when (val r = safeApiCall { api.updateHewan(id, request) }) {
            is Resource.Success -> Resource.Success(r.data.message ?: "Update berhasil")
            is Resource.Error -> r
        }

    suspend fun delete(id: Int): Resource<String> =
        when (val r = safeApiCall { api.deleteHewan(id) }) {
            is Resource.Success -> Resource.Success(r.data.message ?: "Data hewan berhasil dihapus")
            is Resource.Error -> r
        }
}
