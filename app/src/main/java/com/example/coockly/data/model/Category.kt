package com.example.coockly.data.model

/** A meal category (Beef, Dessert, Seafood...) used to filter the main list. */
data class Category(
    val name: String,
    val thumbnailUrl: String?,
    val description: String?
)
