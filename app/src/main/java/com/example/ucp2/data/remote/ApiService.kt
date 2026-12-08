package com.example.ucp2.data.remote

import com.example.ucp2.data.model.BaseResponse
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.model.HewanRequest
import com.example.ucp2.data.model.LoginRequest
import com.example.ucp2.data.model.LoginResponse
import com.example.ucp2.data.model.ProfileResponse
import com.example.ucp2.data.model.UpdateProfileRequest
import com.example.ucp2.data.model.UpdateProfileResponse
import com.example.ucp2.data.model.RegisterRequest
import com.example.ucp2.data.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Kontrak endpoint backend TernakKU (base URL: .../api/v1/).
 * Semua fungsi suspend -> dipanggil dari coroutine (viewModelScope).
 * Dibungkus Response<T> supaya kita bisa membaca status code & errorBody.
 */
interface ApiService {

    // ---------- AUTH (tanpa token) ----------
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    // ---------- PROFILE (wajib token) ----------
    @GET("auth/profile")
    suspend fun getProfile(): Response<ProfileResponse>

    @PUT("auth/profile")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): Response<UpdateProfileResponse>

    // ---------- HEWAN (wajib token, ditambahkan otomatis oleh AuthInterceptor) ----------
    @GET("hewan")
    suspend fun getAllHewan(): Response<BaseResponse<List<Hewan>>>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<BaseResponse<Hewan>>

    @POST("hewan")
    suspend fun createHewan(@Body body: HewanRequest): Response<BaseResponse<Hewan>>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body body: HewanRequest
    ): Response<BaseResponse<Hewan>>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<BaseResponse<Any>>
}
