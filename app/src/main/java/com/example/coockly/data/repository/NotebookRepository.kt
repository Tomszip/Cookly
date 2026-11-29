package com.example.coockly.data.repository

import com.example.coockly.data.local.NotebookDao
import com.example.coockly.data.mapper.toSummary
import com.example.coockly.data.model.Meal
import com.example.coockly.data.model.MealSummary
import com.example.coockly.util.safeCall

/**
 * Entry point to the personal cookbook stored in SQLite.
 * Every call goes through safeCall: SQLite must never block the UI thread,
 * and a database error becomes a Result.failure instead of a crash.
 */
class NotebookRepository(private val dao: NotebookDao) {

    suspend fun save(meal: Meal): Result<Unit> = safeCall { dao.save(meal) }

    suspend fun remove(id: String): Result<Unit> = safeCall { dao.delete(id) }

    /** For the notebook grid: same MealSummary as the main list, so MealAdapter is reused. */
    suspend fun getSavedMeals(): Result<List<MealSummary>> = safeCall {
        dao.getAll().map { it.toSummary() }
    }

    /** The saved copy, used to show the detail without internet. null = not saved. */
    suspend fun getSavedMeal(id: String): Result<Meal?> = safeCall { dao.getById(id) }

    suspend fun isSaved(id: String): Result<Boolean> = safeCall { dao.isSaved(id) }
}
