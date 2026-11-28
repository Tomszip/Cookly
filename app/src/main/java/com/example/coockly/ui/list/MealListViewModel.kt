package com.example.coockly.ui.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coockly.R
import com.example.coockly.data.model.Category
import com.example.coockly.data.model.MealSummary
import com.example.coockly.data.repository.MealRepository
import com.example.coockly.util.UiState
import com.example.coockly.util.toErrorMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * ViewModel of the main screen: the category chips and the list of meals.
 * It survives rotation, so the data isn't downloaded again when the screen turns.
 */
class MealListViewModel(
    private val repository: MealRepository
) : ViewModel() {

    // Mutable only inside the ViewModel; the View gets a read-only LiveData
    private val _categories = MutableLiveData<List<Category>>(emptyList())
    val categories: LiveData<List<Category>> = _categories

    private val _uiState = MutableLiveData<UiState<List<MealSummary>>>(UiState.Loading)
    val uiState: LiveData<UiState<List<MealSummary>>> = _uiState

    /** null until the categories arrive. */
    var selectedCategory: String? = null
        private set

    private var mealsJob: Job? = null

    init {
        loadCategories() // first load: categories, then the meals of the first one
    }

    /** Called when the user taps a chip. Ignores a tap on the category already shown. */
    fun onCategorySelected(category: String) {
        if (category == selectedCategory) return
        selectedCategory = category
        loadMeals(category)
    }

    /** If the categories never arrived, start over; otherwise reload the current category. */
    fun retry() {
        val category = selectedCategory
        if (category == null) loadCategories() else loadMeals(category)
    }

    private fun loadCategories() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.getCategories()
                .onSuccess { categories ->
                    val first = categories.firstOrNull()
                    if (first == null) {
                        _uiState.value = UiState.Error(R.string.list_no_meals)
                        return@onSuccess
                    }
                    // Selected BEFORE publishing the list, so the View draws that chip already checked
                    selectedCategory = first.name
                    _categories.value = categories
                    loadMeals(first.name)
                }
                .onFailure { error -> _uiState.value = UiState.Error(error.toErrorMessage()) }
        }
    }

    private fun loadMeals(category: String) {
        mealsJob?.cancel() // a fast tap on another chip replaces the previous request
        mealsJob = viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.getMealsByCategory(category)
                .onSuccess { meals ->
                    _uiState.value = if (meals.isEmpty()) UiState.Error(R.string.list_no_meals)
                    else UiState.Success(meals)
                }
                .onFailure { error -> _uiState.value = UiState.Error(error.toErrorMessage()) }
        }
    }
}
