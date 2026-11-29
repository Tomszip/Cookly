package com.example.coockly.data.mapper

import com.example.coockly.data.model.Category
import com.example.coockly.data.model.Ingredient
import com.example.coockly.data.model.Meal
import com.example.coockly.data.model.MealSummary
import com.example.coockly.data.remote.dto.CategoryDto
import com.example.coockly.data.remote.dto.IngredientDto
import com.example.coockly.data.remote.dto.MealDto

/**
 * Mapper: converts the API DTOs into the app models.
 * The rest of the app never sees the JSON format, so if the API changes only this file changes.
 * Each function returns null when the item has no id/name, so callers can use mapNotNull.
 */

/** The API serves a lighter copy of every image when "/preview" is appended to the url. */
private const val PREVIEW_SUFFIX = "/preview"

/** A line that only says "step 1", "STEP 2:"... (some recipes use them as titles). */
private val STEP_TITLE = Regex("""^step\s*\d+:?$""", RegexOption.IGNORE_CASE)

/** A number at the start of a line: "1. ", "2) "... (we number the steps ourselves). */
private val STEP_NUMBER = Regex("""^\d+[.)]\s*""")

fun MealDto.toSummary(): MealSummary? {
    val id = id ?: return null
    val name = name ?: return null
    return MealSummary(id, name, thumbnailUrl?.let { it + PREVIEW_SUFFIX })
}

fun MealDto.toMeal(): Meal? {
    val id = id ?: return null
    val name = name ?: return null
    return Meal(
        id = id,
        name = name,
        category = category.nullIfBlank(),
        area = area.nullIfBlank() ?: country.nullIfBlank(), // newer meals only fill strCountry
        thumbnailUrl = thumbnailUrl,
        ingredients = ingredients.orEmpty().map { it.toIngredient() },
        steps = instructions.toSteps(),
        tags = tags.orEmpty().split(",").mapNotNull { it.nullIfBlank()?.trim() },
        youtubeUrl = youtubeUrl.nullIfBlank()
    )
}

/** A complete (saved) meal shown in a grid: same small "/preview" image as the API lists. */
fun Meal.toSummary() = MealSummary(id, name, thumbnailUrl?.let { it + PREVIEW_SUFFIX })

fun CategoryDto.toCategory(): Category? {
    val name = name ?: return null
    return Category(name, thumbnailUrl, description)
}

private fun IngredientDto.toIngredient() = Ingredient(name, measure)

/**
 * The instructions come as one text with a line break between steps.
 * Example: "1. Preheat oven.\r\nstep 2\r\nMix it." -> ["Preheat oven.", "Mix it."]
 */
private fun String?.toSteps(): List<String> =
    orEmpty()
        .lines() // splits on \n and \r\n
        .map { it.trim() }
        .filterNot { it.isEmpty() || STEP_TITLE.matches(it) }
        .map { it.replace(STEP_NUMBER, "") }

private fun String?.nullIfBlank(): String? = this?.takeIf { it.isNotBlank() }
