package com.example.coockly.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coockly.data.model.Meal
import com.example.coockly.data.repository.MealRepository
import com.example.coockly.util.UiState
import com.example.coockly.util.toErrorMessage
import kotlinx.coroutines.launch

/**
 * ViewModel of the detail screen: downloads the complete recipe (lookup.php) by its id.
 * In step 6 it will also save / remove the recipe from the notebook.
 */
class DetailViewModel(
    private val repository: MealRepository
) : ViewModel() {

    private val _uiState = MutableLiveData<UiState<Meal>>(UiState.Loading)
    val uiState: LiveData<UiState<Meal>> = _uiState

    private var mealId: String? = null

    /** Safe to call on every onCreate: after a rotation the id is the same, so it doesn't reload. */
    fun load(id: String) {
        if (id == mealId) return
        mealId = id
        loadMeal(id)
    }

    fun retry() {
        mealId?.let { loadMeal(it) }
    }

    private fun loadMeal(id: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.getMealById(id)
                .onSuccess { meal -> _uiState.value = UiState.Success(meal) }
                .onFailure { error -> _uiState.value = UiState.Error(error.toErrorMessage()) }
        }
    }
}
