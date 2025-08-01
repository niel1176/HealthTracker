package com.example.healthtracker.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://trackapi.nutritionix.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: NutritionixApi = retrofit.create(NutritionixApi::class.java)
}
