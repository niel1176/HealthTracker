package com.example.healthtracker

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.healthtracker.model.AppDatabase
import com.example.healthtracker.model.Meal
import com.example.healthtracker.model.MealAdapter
import com.example.healthtracker.network.ApiClient
import com.example.healthtracker.network.FoodRequest
import com.example.healthtracker.network.FoodResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var mealDao: com.example.healthtracker.model.MealDao

    private lateinit var mealNameEditText: EditText
    private lateinit var quantityEditText: EditText
    private lateinit var caloriesEditText: EditText
    private lateinit var proteinEditText: EditText
    private lateinit var fatEditText: EditText
    private lateinit var carbsEditText: EditText
    private lateinit var addMealButton: Button
    private lateinit var todaySummaryTextView: TextView
    private lateinit var mealRecyclerView: RecyclerView
    private lateinit var mealAdapter: MealAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Room DB
        db = AppDatabase.getDatabase(this)
        mealDao = db.mealDao()

        // Find views
        mealNameEditText = findViewById(R.id.mealNameEditText)
        quantityEditText = findViewById(R.id.quantityEditText)
        caloriesEditText = findViewById(R.id.caloriesEditText)
        proteinEditText = findViewById(R.id.proteinEditText)
        fatEditText = findViewById(R.id.fatEditText)
        carbsEditText = findViewById(R.id.carbsEditText)
        addMealButton = findViewById(R.id.addMealButton)
        todaySummaryTextView = findViewById(R.id.todaySummaryTextView)
        mealRecyclerView = findViewById(R.id.mealRecyclerView)

        // Food suggestions
        val foodSuggestions = listOf("2 eggs", "banana", "apple", "100g rice", "1 scoop whey", "peanut butter")
        val foodAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, foodSuggestions)
        (mealNameEditText as AutoCompleteTextView).setAdapter(foodAdapter)

        // On selecting food, fetch nutrition
        (mealNameEditText as AutoCompleteTextView).setOnItemClickListener { parent, _, position, _ ->
            val selected = parent.getItemAtPosition(position).toString()
            fetchNutrition(selected)
        }

        // RecyclerView setup
        mealAdapter = MealAdapter(emptyList())
        mealRecyclerView.layoutManager = LinearLayoutManager(this)
        mealRecyclerView.adapter = mealAdapter

        // Load today's total summary
        loadTodaySummary()

        // On Add button click
        addMealButton.setOnClickListener {
            val name = mealNameEditText.text.toString()
            val quantity = quantityEditText.text.toString()
            val calories = caloriesEditText.text.toString().toIntOrNull() ?: 0
            val protein = proteinEditText.text.toString().toIntOrNull() ?: 0
            val date = LocalDate.now().toString()

            if (name.isNotEmpty() && quantity.isNotEmpty()) {
                val meal = Meal(name = name, quantity = quantity, calories = calories, protein = protein, date = date)

                lifecycleScope.launch(Dispatchers.IO) {
                    mealDao.insertMeal(meal)
                    runOnUiThread {
                        Toast.makeText(this@MainActivity, "Meal added!", Toast.LENGTH_SHORT).show()
                        clearInputs()
                        loadTodaySummary()
                    }
                }
            } else {
                Toast.makeText(this, "Please enter meal name and quantity", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Function to clear input fields
    private fun clearInputs() {
        mealNameEditText.text.clear()
        quantityEditText.text.clear()
        caloriesEditText.text.clear()
        proteinEditText.text.clear()
        fatEditText.text.clear()
        carbsEditText.text.clear()
    }

    // Load today's total calories and protein
    private fun loadTodaySummary() {
        val today = LocalDate.now().toString()
        lifecycleScope.launch(Dispatchers.IO) {
            val meals = mealDao.getMealsByDate(today)
            val totalCalories = meals.sumOf { it.calories }
            val totalProtein = meals.sumOf { it.protein }

            runOnUiThread {
                todaySummaryTextView.text = "Today's Totals: $totalCalories kcal | $totalProtein g protein"
                mealAdapter.updateMeals(meals)
            }
        }
    }

    // Fetch nutrition info from Nutritionix API
    private fun fetchNutrition(query: String) {
        val request = FoodRequest(query)

        ApiClient.api.getNutrition(request).enqueue(object : Callback<FoodResponse> {
            override fun onResponse(call: Call<FoodResponse>, response: Response<FoodResponse>) {
                val food = response.body()?.foods?.firstOrNull()
                if (food != null) {
                    caloriesEditText.setText(food.nf_calories.toInt().toString())
                    proteinEditText.setText(food.nf_protein.toInt().toString())
                    fatEditText.setText(food.nf_total_fat?.toInt()?.toString() ?: "0")
                    carbsEditText.setText(food.nf_total_carbohydrate?.toInt()?.toString() ?: "0")
                } else {
                    Toast.makeText(this@MainActivity, "Food not found", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<FoodResponse>, t: Throwable) {
                Toast.makeText(this@MainActivity, "API error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
