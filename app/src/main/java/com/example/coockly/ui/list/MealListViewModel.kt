package com.example.coockly.ui.list

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coockly.R
import com.example.coockly.data.local.PreferencesManager
import com.example.coockly.data.model.Category
import com.example.coockly.data.model.MealSummary
import com.example.coockly.data.repository.MealRepository
import com.example.coockly.util.UiState
import com.example.coockly.util.toErrorMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ViewModel of the main screen: category chips, search box and the list of meals.
 * The list shows the selected category, or the search results while there is a query.
 * It survives rotation, so the data isn't downloaded again when the screen turns.
 */
class MealListViewModel(
    private val repository: MealRepository,
    private val preferences: PreferencesManager
) : ViewModel() {

    // Mutable only inside the ViewModel; the View gets a read-only LiveData
    private val _categories = MutableLiveData<List<Category>>(emptyList())
    val categories: LiveData<List<Category>> = _categories

    private val _uiState = MutableLiveData<UiState<List<MealSummary>>>(UiState.Loading)
    val uiState: LiveData<UiState<List<MealSummary>>> = _uiState

    /** true while there is text in the search box: the View hides the category chips. */
    private val _isSearching = MutableLiveData(false)
    val isSearching: LiveData<Boolean> = _isSearching

    /** null until the categories arrive. */
    var selectedCategory: String? = null
        private set

    var currentQuery: String = ""
        private set

    var searchType: SearchType = SearchType.NAME
        private set

    /** The only meals request running: a new category or search cancels the previous one. */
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

    /**
     * Called on every keystroke (real-time search).
     * Blank text goes back to the selected category; otherwise it searches after a short pause.
     */
    fun onQueryChanged(query: String) {
        if (query == currentQuery) return
        currentQuery = query
        _isSearching.value = query.isNotBlank()
        if (query.isBlank()) showSelectedCategory() else search(DEBOUNCE_MILLIS)
    }

    /** Name <-> ingredient. If there is a query, searches again with the new type. */
    fun onSearchTypeChanged(type: SearchType) {
        if (type == searchType) return
        searchType = type
        if (currentQuery.isNotBlank()) search()
    }

    /**
     * Moon / sun button: switches to the opposite of what is on screen and saves the choice.
     * @param isDarkNow what the screen shows now (the user's choice or the phone's setting).
     * @return the new value, for the View to apply.
     */
    fun toggleTheme(isDarkNow: Boolean): Boolean {
        val newDarkMode = !isDarkNow
        preferences.darkMode = newDarkMode
        return newDarkMode
    }

    /** Repeats whatever failed: the search, the category or the whole first load. */
    fun retry() {
        if (currentQuery.isNotBlank()) search() else showSelectedCategory()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.getCategories()
                .onSuccess { categories ->
                    val first = categories.firstOrNull()
                    if (first == null) {
                        _uiState.value = UiState.Empty(R.string.list_no_meals)
                        return@onSuccess
                    }
                    // Selected BEFORE publishing the list, so the View draws that chip already checked
                    selectedCategory = first.name
                    _categories.value = categories
                    if (currentQuery.isBlank()) loadMeals(first.name) // the user may be searching already
                }
                .onFailure { error -> _uiState.value = UiState.Error(error.toErrorMessage()) }
        }
    }

    /** If the categories never arrived (e.g. no internet at start), start over. */
    private fun showSelectedCategory() {
        val category = selectedCategory
        if (category == null) loadCategories() else loadMeals(category)
    }

    private fun loadMeals(category: String) =
        launchMealsRequest(emptyMessage = R.string.list_no_meals) {
            repository.getMealsByCategory(category)
        }

    private fun search(debounceMillis: Long = 0) {
        val query = currentQuery
        val type = searchType
        launchMealsRequest(emptyMessage = R.string.search_no_results, debounceMillis) {
            when (type) {
                SearchType.NAME -> repository.searchMealsByName(query)
                SearchType.INGREDIENT -> repository.searchMealsByIngredient(query)
            }
        }
    }

    /**
     * Runs one meals request at a time and turns its Result into a UiState.
     * @param emptyMessage shown when the request works but finds nothing.
     * @param debounceMillis wait before calling the API; a new keystroke cancels the wait.
     */
    private fun launchMealsRequest(
        @StringRes emptyMessage: Int,
        debounceMillis: Long = 0,
        request: suspend () -> Result<List<MealSummary>>
    ) {
        mealsJob?.cancel() // a fast tap or keystroke replaces the previous request
        mealsJob = viewModelScope.launch {
            delay(debounceMillis) // cancelled here if the user keeps typing: no API call
            _uiState.value = UiState.Loading
            request()
                .onSuccess { meals ->
                    _uiState.value = if (meals.isEmpty()) UiState.Empty(emptyMessage)
                    else UiState.Success(meals)
                }
                .onFailure { error -> _uiState.value = UiState.Error(error.toErrorMessage()) }
        }
    }

    private companion object {
        /** Pause after the last keystroke before searching. */
        const val DEBOUNCE_MILLIS = 500L
    }
}
