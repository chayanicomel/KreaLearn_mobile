package com.example.krealearn.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // GANTI dengan API URL dan publishable key project Supabase KreaLearn.
    // Jangan gunakan secret key / service_role key pada aplikasi Android.
    const val BASE_URL = "https://dywiewkzyuilqcyxlxbx.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_Ov96szhWAXgukq4IQST4hA_WWpsbWZU"

    val service: KreaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(KreaApiService::class.java)
    }
}
