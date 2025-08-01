package com.example.healthtracker.network

import retrofit2.http.*
import retrofit2.Call

data class FoodRequest(val query: String)

interface NutritionixApi {
    @Headers(
        "x-app-id: 0912add39500bf38c8d132b965911455",
        "x-app-key: 0912add39500bf38c8d132b965911455",
        "Content-Type: application/json"
    )
    @POST("v2/natural/nutrients")
    fun getNutrition(@Body request: FoodRequest): Call<FoodResponse>
}
