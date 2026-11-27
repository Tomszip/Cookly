package com.example.coockly.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Body of filter.php, search.php and lookup.php: {"meals": [...]}.
 * When nothing matches, the API answers {"meals": null}, so the list is nullable.
 */
data class MealsResponse(
    @SerializedName("meals") val meals: List<MealDto>?
)

/**
 * DTO (Data Transfer Object): mirrors the JSON of one meal exactly as the API sends it.
 * Everything is nullable because we don't control the API; the mapper decides the defaults.
 * filter.php only fills id, name and thumbnail; the rest stays null.
 */
data class MealDto(
    @SerializedName("idMeal") val id: String?,
    @SerializedName("strMeal") val name: String?,
    @SerializedName("strMealThumb") val thumbnailUrl: String?,
    @SerializedName("strCategory") val category: String?,
    @SerializedName("strArea") val area: String?,
    @SerializedName("strCountry") val country: String?,
    @SerializedName("strInstructions") val instructions: String?,
    @SerializedName("strTags") val tags: String?,
    @SerializedName("strYoutube") val youtubeUrl: String?,
    // Not a JSON key: built by MealDtoDeserializer from strIngredient1..20 / strMeasure1..20
    val ingredients: List<IngredientDto>? = null
)

data class IngredientDto(
    val name: String,
    val measure: String
)
