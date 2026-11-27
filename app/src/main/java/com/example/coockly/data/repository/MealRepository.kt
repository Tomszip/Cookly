package com.example.coockly.data.repository

import com.example.coockly.data.mapper.toCategory
import com.example.coockly.data.mapper.toMeal
import com.example.coockly.data.mapper.toSummary
import com.example.coockly.data.model.Category
import com.example.coockly.data.model.Meal
import com.example.coockly.data.model.MealSummary
import com.example.coockly.data.remote.MealApi
import com.example.coockly.data.remote.RetrofitClient
import com.example.coockly.data.remote.dto.MealsResponse
import com.example.coockly.util.safeCall

/**
 * Repository pattern: the single entry point to the recipe data.
 * ViewModels talk to this class and never to Retrofit or the DTOs.
 *
 * @param api injected through the constructor (manual Dependency Injection),
 * so a fake implementation could replace it in tests.
 */
class MealRepository(
    private val api: MealApi = RetrofitClient.api
) {

    suspend fun getCategories(): Result<List<Category>> = safeCall {
        api.getCategories().categories.orEmpty().mapNotNull { it.toCategory() }
    }

    suspend fun getMealsByCategory(category: String): Result<List<MealSummary>> = safeCall {
        api.getMealsByCategory(category).toSummaries()
    }

    suspend fun searchMealsByName(name: String): Result<List<MealSummary>> = safeCall {
        api.searchMealsByName(name.trim()).toSummaries()
    }

    suspend fun searchMealsByIngredient(ingredient: String): Result<List<MealSummary>> = safeCall {
        api.getMealsByIngredient(ingredient.trim()).toSummaries()
    }

    /** lookup.php answers {"meals": null} for an unknown id: we turn that into an error. */
    suspend fun getMealById(id: String): Result<Meal> = safeCall {
        api.getMealById(id).meals?.firstOrNull()?.toMeal()
            ?: throw NoSuchElementException("Meal $id not found")
    }

    /** "meals": null (no results) becomes an empty list, never a crash. */
    private fun MealsResponse.toSummaries(): List<MealSummary> =
        meals.orEmpty().mapNotNull { it.toSummary() }
}
