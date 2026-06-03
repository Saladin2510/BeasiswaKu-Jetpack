package com.saladin.beasiswaku_jetpack.data.api

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // RAHASIA EMULATOR: Jika kamu pakai Emulator, kamu TIDAK BISA pakai 127.0.0.1.
    // Android menggunakan IP khusus 10.0.2.2 untuk mengenali localhost komputer.
    //    Local
    private const val BASE_URL = "http://:8000/"
    //    Deploy
//    private const val BASE_URL = "http://dnc3is11.infinityfree.com/"

    var authToken: String? = null
    // Membuat "Satpam" OkHttpClient
    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val requestBuilder = chain.request().newBuilder()

            // Jika authToken tidak kosong, pasang sebagai "ID Card" di Header
            authToken?.let {
                requestBuilder.addHeader("Authorization", "Bearer $it")
            }

            chain.proceed(requestBuilder.build())
        }
        .build()

    val api: BeasiswaApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BeasiswaApi::class.java)
    }
}