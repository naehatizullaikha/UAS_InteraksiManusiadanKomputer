package com.yuudev.peminjamanruangkelas.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL =
        "https://script.google.com/macros/s/AKfycbxVuoVcUAmDt6U8SeIzr-fvfwPepx8s_3unl006yAdQaIwdLLLyvPj5Jb4jP-Z4fSmT/"

    val api: ApiService by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(ApiService::class.java)

    }
}