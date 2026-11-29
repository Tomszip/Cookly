package com.example.coockly.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.coockly.data.repository.MealRepository
import com.example.coockly.ui.detail.DetailViewModel
import com.example.coockly.ui.list.MealListViewModel

/**
 * Factory pattern: Android creates ViewModels by itself and only knows empty constructors.
 * This class tells it how to build the ones that need parameters (the repository).
 * Android calls create() only when the ViewModel doesn't exist yet (not after a rotation).
 */
class ViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST") // safe: each branch returns the class that was asked for
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(MealListViewModel::class.java) ->
            MealListViewModel(MealRepository())

        modelClass.isAssignableFrom(DetailViewModel::class.java) ->
            DetailViewModel(MealRepository())

        else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    } as T
}
