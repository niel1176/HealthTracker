package com.example.healthtracker.model

import androidx.room.*

@Dao
interface MealDao {

    @Insert
    suspend fun insertMeal(meal: Meal)

    @Query("SELECT * FROM meals WHERE date = :today")
    suspend fun getMealsByDate(today: String): List<Meal>

    @Query("DELETE FROM meals")
    suspend fun clearAll()
}
