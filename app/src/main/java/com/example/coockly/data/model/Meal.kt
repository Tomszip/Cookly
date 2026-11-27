package com.example.coockly.data.model

/**
 * A complete recipe, ready to be shown in the detail screen.
 * Unlike the API JSON, ingredients and steps are already real lists.
 */
data class Meal(
    val id: String,
    val name: String,
    val category: String?,
    val area: String?,
    val thumbnailUrl: String?, // full size image
    val ingredients: List<Ingredient>,
    val steps: List<String>,
    val tags: List<String>,
    val youtubeUrl: String?
)

/** One line of the ingredient list, e.g. name = "soy sauce", measure = "3/4 cup". */
data class Ingredient(
    val name: String,
    val measure: String
)
