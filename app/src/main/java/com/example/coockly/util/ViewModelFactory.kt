package com.example.coockly.util

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.coockly.data.local.CooklyDbHelper
import com.example.coockly.data.local.NotebookDao
import com.example.coockly.data.local.PreferencesManager
import com.example.coockly.data.repository.MealRepository
import com.example.coockly.data.repository.NotebookRepository
import com.example.coockly.ui.detail.DetailViewModel
import com.example.coockly.ui.list.MealListViewModel
import com.example.coockly.ui.notebook.NotebookViewModel

/**
 * Factory pattern: Android creates ViewModels by itself and only knows empty constructors.
 * This class tells it how to build the ones that need parameters (the repositories).
 * Android calls create() only when the ViewModel doesn't exist yet (not after a rotation).
 *
 * @param context needed to open the SQLite database and the preferences. The application context is kept
 * (not the Activity), so a destroyed screen is never held in memory.
 */
class ViewModelFactory(context: Context) : ViewModelProvider.Factory {

    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST") // safe: each branch returns the class that was asked for
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(MealListViewModel::class.java) ->
            MealListViewModel(MealRepository(), PreferencesManager(appContext))

        modelClass.isAssignableFrom(DetailViewModel::class.java) ->
            DetailViewModel(MealRepository(), notebookRepository())

        modelClass.isAssignableFrom(NotebookViewModel::class.java) ->
            NotebookViewModel(notebookRepository())

        else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    } as T

    /** Builds the whole SQLite chain: DbHelper (singleton) -> DAO -> Repository. */
    private fun notebookRepository() =
        NotebookRepository(NotebookDao(CooklyDbHelper.getInstance(appContext)))
}
