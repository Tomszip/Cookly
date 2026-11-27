package com.example.coockly.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Body of categories.php: {"categories": [...]}. */
data class CategoriesResponse(
    @SerializedName("categories") val categories: List<CategoryDto>?
)

data class CategoryDto(
    @SerializedName("strCategory") val name: String?,
    @SerializedName("strCategoryThumb") val thumbnailUrl: String?,
    @SerializedName("strCategoryDescription") val description: String?
)
