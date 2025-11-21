package com.fronttsanta.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.fronttsanta.model.Employee
import com.fronttsanta.network.ApiService

object RetrofitClient {
    private const val BASE_URL = "http://192.168.43.124:8000/api/" // utilise 10.0.2.2 pour accéder au localhost de ton PC depuis l'émulateur Android

    val instance: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(ApiService::class.java)
    }
}
