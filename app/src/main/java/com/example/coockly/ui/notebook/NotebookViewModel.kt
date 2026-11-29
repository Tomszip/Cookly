package com.example.coockly.ui.notebook

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coockly.R
import com.example.coockly.data.model.MealSummary
import com.example.coockly.data.repository.NotebookRepository
import com.example.coockly.util.UiState
import com.example.coockly.util.toErrorMessage
import kotlinx.coroutines.launch

/**
 * ViewModel of "Mi libreta": the recipes saved in SQLite.
 * Everything comes from the phone, so it works without internet.
 */
class NotebookViewModel(
    private val repository: NotebookRepository
) : ViewModel() {

    private val _uiState = MutableLiveData<UiState<List<MealSummary>>>(UiState.Loading)
    val uiState: LiveData<UiState<List<MealSummary>>> = _uiState

    /**
     * Reads the notebook again. Called every time the tab becomes visible,
     * because a recipe may have been saved or removed in the detail screen.
     * No Loading state here: SQLite answers in milliseconds, so the list doesn't flicker.
     */
    fun load() {
        viewModelScope.launch {
            repository.getSavedMeals()
                .onSuccess { meals ->
                    _uiState.value = if (meals.isEmpty()) UiState.Empty(R.string.notebook_empty)
                    else UiState.Success(meals)
                }
                .onFailure { error -> _uiState.value = UiState.Error(error.toErrorMessage()) }
        }
    }
}
