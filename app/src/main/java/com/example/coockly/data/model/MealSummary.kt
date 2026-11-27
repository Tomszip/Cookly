package com.example.coockly.data.model

/**
 * The short version of a meal, used by the lists.
 * It's all filter.php returns, so it's enough for a row but not for the detail.
 */
data class MealSummary(
    val id: String,
    val name: String,
    val thumbnailUrl: String? // small "/preview" image, light enough for a list
)
