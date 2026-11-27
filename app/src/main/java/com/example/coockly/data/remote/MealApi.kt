package com.example.coockly.data.remote

import com.example.coockly.data.remote.dto.CategoriesResponse
import com.example.coockly.data.remote.dto.MealsResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit definition of the TheMealDB endpoints used by the app.
 * Base URL: https://www.themealdb.com/api/json/v1/1/
 * We only declare WHAT to call; Retrofit generates the code that makes the request.
 */
interface MealApi {

    /** categories.php -> the 14 categories with image and description. */
    @GET("categories.php")
    suspend fun getCategories(): CategoriesResponse

    /** filter.php?c=Seafood -> only id, name and thumbnail of each meal. */
    @GET("filter.php")
    suspend fun getMealsByCategory(@Query("c") category: String): MealsResponse

    /** filter.php?i=chicken breast -> only id, name and thumbnail of each meal. */
    @GET("filter.php")
    suspend fun getMealsByIngredient(@Query("i") ingredient: String): MealsResponse

    /** search.php?s=arrabiata -> complete meals whose name contains the text. */
    @GET("search.php")
    suspend fun searchMealsByName(@Query("s") name: String): MealsResponse

    /** lookup.php?i=52772 -> a list with the complete meal (or null if the id doesn't exist). */
    @GET("lookup.php")
    suspend fun getMealById(@Query("i") id: String): MealsResponse
}
