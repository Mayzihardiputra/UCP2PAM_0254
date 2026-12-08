package com.example.ucp2.data.model

import com.google.gson.annotations.SerializedName

/**
 * Representasi 1 baris tabel Katalog (model Sequelize "Hewan" di backend).
 */
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,   // format YYYY-MM-DD, boleh kosong
    val harga: Int,
    val status: String,          // "tersedia" | "terjual"
    val createdAt: String?,
    val updatedAt: String?
)

/** Body untuk POST /hewan dan PUT /hewan/{id}. */
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

/** Bentuk umum response endpoint /hewan: { success, message, data }. */
data class BaseResponse<T>(
    val success: Boolean?,
    val message: String?,
    val data: T?
)

object StatusHewan {
    const val TERSEDIA = "tersedia"
    const val TERJUAL = "terjual"
}
