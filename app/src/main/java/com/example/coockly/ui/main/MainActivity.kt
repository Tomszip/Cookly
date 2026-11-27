package com.example.coockly.ui.main

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.coockly.data.repository.MealRepository
import com.example.coockly.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

/**
 * Entry point of the app. For now it only shows the base layout;
 * in step 3 it will host the main Fragments and the bottom navigation.
 */
class MainActivity : AppCompatActivity() {

    // ViewBinding: a generated class with a typed reference to every view of activity_main.xml
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarsPadding()
        testDataLayer() // TEMP (step 2): removed in step 3
    }

    /** TEMP (step 2): calls the repository and prints the results in Logcat (tag "CooklyTest"). */
    private fun testDataLayer() {
        val repository = MealRepository()
        lifecycleScope.launch {
            repository.getCategories()
                .onSuccess { Log.d(TAG, "Categories: ${it.map { c -> c.name }}") }
                .onFailure { Log.e(TAG, "Categories failed", it) }

            repository.getMealsByCategory("Seafood")
                .onSuccess { Log.d(TAG, "Seafood: ${it.size} meals, first = ${it.firstOrNull()}") }
                .onFailure { Log.e(TAG, "Seafood failed", it) }

            repository.searchMealsByName("zzzz") // no results: must be an empty list, not a crash
                .onSuccess { Log.d(TAG, "Search 'zzzz': ${it.size} meals") }
                .onFailure { Log.e(TAG, "Search failed", it) }

            repository.getMealById("52772")
                .onSuccess { meal ->
                    Log.d(TAG, "Detail: ${meal.name} | ${meal.category} | ${meal.area}")
                    meal.ingredients.forEach { Log.d(TAG, "  - ${it.measure} ${it.name}") }
                    meal.steps.forEachIndexed { i, step -> Log.d(TAG, "  ${i + 1}. $step") }
                }
                .onFailure { Log.e(TAG, "Detail failed", it) }
        }
    }

    /** Keeps the content away from the status bar and the navigation bar. */
    private fun applySystemBarsPadding() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }

    private companion object {
        const val TAG = "CooklyTest"
    }
}
