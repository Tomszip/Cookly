package com.example.coockly.ui.detail

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coockly.R
import com.example.coockly.data.model.Meal
import com.example.coockly.data.repository.MealRepository
import com.example.coockly.data.repository.NotebookRepository
import com.example.coockly.util.UiState
import com.example.coockly.util.toErrorMessage
import kotlinx.coroutines.launch

/**
 * ViewModel of the detail screen.
 * Downloads the complete recipe (lookup.php) by its id, falls back to the saved copy
 * when there is no internet, and saves / removes the recipe from the notebook.
 */
class DetailViewModel(
    private val mealRepository: MealRepository,
    private val notebookRepository: NotebookRepository
) : ViewModel() {

    private val _uiState = MutableLiveData<UiState<Meal>>(UiState.Loading)
    val uiState: LiveData<UiState<Meal>> = _uiState

    /** true if the recipe is in the notebook: the button says "Quitar" instead of "Guardar". */
    private val _isSaved = MutableLiveData(false)
    val isSaved: LiveData<Boolean> = _isSaved

    /** One-time message (Snackbar). The View clears it with onMessageShown(). */
    private val _message = MutableLiveData<Int?>(null)
    val message: LiveData<Int?> = _message

    private var mealId: String? = null

    /** Safe to call on every onCreate: after a rotation the id is the same, so it doesn't reload. */
    fun load(id: String) {
        if (id == mealId) return
        mealId = id
        loadMeal(id)
        loadSavedStatus(id)
    }

    fun retry() {
        mealId?.let { loadMeal(it) }
    }

    /** Saves the recipe if it isn't in the notebook, removes it if it is. */
    fun onToggleSaved() {
        val meal = (_uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            if (_isSaved.value == true) {
                notebookRepository.remove(meal.id)
                    .onSuccess { updateSaved(false, R.string.notebook_removed) }
                    .onFailure { showMessage(it.toErrorMessage()) }
            } else {
                notebookRepository.save(meal)
                    .onSuccess { updateSaved(true, R.string.notebook_saved) }
                    .onFailure { showMessage(it.toErrorMessage()) }
            }
        }
    }

    fun onMessageShown() {
        _message.value = null
    }

    private fun loadMeal(id: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            mealRepository.getMealById(id)
                .onSuccess { meal -> _uiState.value = UiState.Success(meal) }
                .onFailure { error -> showSavedCopyOrError(id, error) }
        }
    }

    /** Offline support: if the API fails but the recipe is in the notebook, show the saved copy. */
    private suspend fun showSavedCopyOrError(id: String, error: Throwable) {
        val savedCopy = notebookRepository.getSavedMeal(id).getOrNull()
        if (savedCopy != null) {
            _uiState.value = UiState.Success(savedCopy)
            showMessage(R.string.notebook_offline_copy)
        } else {
            _uiState.value = UiState.Error(error.toErrorMessage())
        }
    }

    private fun loadSavedStatus(id: String) {
        viewModelScope.launch {
            notebookRepository.isSaved(id).onSuccess { _isSaved.value = it }
        }
    }

    private fun updateSaved(saved: Boolean, @StringRes messageRes: Int) {
        _isSaved.value = saved
        showMessage(messageRes)
    }

    private fun showMessage(@StringRes messageRes: Int) {
        _message.value = messageRes
    }
}
