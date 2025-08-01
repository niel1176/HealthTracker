package com.example.healthtracker.network

data class FoodResponse(
    val foods: List<Food>
)

data class Food(
    val food_name: String,
    val nf_calories: Float,
    val nf_protein: Float,
    val nf_total_fat: Float?,             // ✅ added
    val nf_total_carbohydrate: Float?     // ✅ added
)
