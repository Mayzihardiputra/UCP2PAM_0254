package com.example.ucp2.data.remote

import com.google.gson.GsonBuilder
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    /**
     * 10.0.2.2 = alamat "localhost" laptop jika dilihat dari Emulator Android.
     * Jika memakai HP fisik, ganti dengan IP laptop (cek `ipconfig`), misal http://192.168.1.5:3000/api/v1/
     */
    const val BASE_URL = "http://10.0.2.2:3000/api/v1/"

    fun create(authInterceptor: Interceptor): ApiService {
        // Mencetak request/response ke Logcat (tag: okhttp.OkHttpClient) -> memudahkan debugging
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor) // tempel header Authorization: Bearer <token>
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        // serializeNulls: tanggal_lahir yang dikosongkan tetap dikirim sebagai null
        val gson = GsonBuilder().serializeNulls().create()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }
}
