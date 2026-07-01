package com.caterlink.app.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Penyedia Retrofit untuk backend CaterLink (stub - belum aktif pada tahap offline).
 */
object RetrofitClient {

    // Ganti dengan base URL backend produksi saat tersedia.
    private const val BASE_URL = "https://api.caterlink.example/v1/"

    fun create(): CaterLinkApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CaterLinkApiService::class.java)
    }
}
