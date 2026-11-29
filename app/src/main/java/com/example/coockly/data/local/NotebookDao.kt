package com.example.coockly.data.local

import android.content.ContentValues
import android.database.Cursor
import android.database.DatabaseUtils
import android.database.sqlite.SQLiteDatabase
import com.example.coockly.data.local.CooklyDbHelper.Companion.COL_AREA
import com.example.coockly.data.local.CooklyDbHelper.Companion.COL_CATEGORY
import com.example.coockly.data.local.CooklyDbHelper.Companion.COL_ID
import com.example.coockly.data.local.CooklyDbHelper.Companion.COL_INGREDIENTS
import com.example.coockly.data.local.CooklyDbHelper.Companion.COL_NAME
import com.example.coockly.data.local.CooklyDbHelper.Companion.COL_SAVED_AT
import com.example.coockly.data.local.CooklyDbHelper.Companion.COL_STEPS
import com.example.coockly.data.local.CooklyDbHelper.Companion.COL_TAGS
import com.example.coockly.data.local.CooklyDbHelper.Companion.COL_THUMBNAIL
import com.example.coockly.data.local.CooklyDbHelper.Companion.COL_YOUTUBE
import com.example.coockly.data.local.CooklyDbHelper.Companion.TABLE_SAVED_MEALS
import com.example.coockly.data.model.Ingredient
import com.example.coockly.data.model.Meal
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * DAO (Data Access Object): the only class that writes SQL for the notebook.
 * Its functions are blocking, so callers must run them off the main thread (safeCall does it).
 *
 * SQL columns hold single values, not lists: ingredients and steps are stored as JSON text
 * with Gson, e.g. [{"name":"water","measure":"1/2 cup"}].
 */
class NotebookDao(
    private val dbHelper: CooklyDbHelper,
    private val gson: Gson = Gson()
) {

    /** Inserts the recipe, or replaces it if it was already saved. */
    fun save(meal: Meal) {
        dbHelper.writableDatabase.insertWithOnConflict(
            TABLE_SAVED_MEALS, null, meal.toContentValues(), SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun delete(id: String) {
        // "?" + arrayOf(id): the value is passed apart from the SQL (prevents SQL injection)
        dbHelper.writableDatabase.delete(TABLE_SAVED_MEALS, "$COL_ID = ?", arrayOf(id))
    }

    /** Every saved recipe, newest first. */
    fun getAll(): List<Meal> =
        dbHelper.readableDatabase.query(
            TABLE_SAVED_MEALS, null, null, null, null, null, "$COL_SAVED_AT DESC"
        ).use { cursor -> // use{} always closes the cursor, even if something fails
            val meals = mutableListOf<Meal>()
            while (cursor.moveToNext()) meals.add(cursor.toMeal())
            meals
        }

    /** The saved copy of one recipe, or null if it isn't in the notebook. */
    fun getById(id: String): Meal? =
        dbHelper.readableDatabase.query(
            TABLE_SAVED_MEALS, null, "$COL_ID = ?", arrayOf(id), null, null, null
        ).use { cursor -> if (cursor.moveToFirst()) cursor.toMeal() else null }

    fun isSaved(id: String): Boolean =
        DatabaseUtils.queryNumEntries(
            dbHelper.readableDatabase, TABLE_SAVED_MEALS, "$COL_ID = ?", arrayOf(id)
        ) > 0

    /** Meal -> row. */
    private fun Meal.toContentValues() = ContentValues().apply {
        put(COL_ID, id)
        put(COL_NAME, name)
        put(COL_CATEGORY, category)
        put(COL_AREA, area)
        put(COL_THUMBNAIL, thumbnailUrl)
        put(COL_INGREDIENTS, gson.toJson(ingredients))
        put(COL_STEPS, gson.toJson(steps))
        put(COL_TAGS, tags.joinToString(","))
        put(COL_YOUTUBE, youtubeUrl)
        put(COL_SAVED_AT, System.currentTimeMillis())
    }

    /** Row -> Meal. */
    private fun Cursor.toMeal() = Meal(
        id = text(COL_ID).orEmpty(),
        name = text(COL_NAME).orEmpty(),
        category = text(COL_CATEGORY),
        area = text(COL_AREA),
        thumbnailUrl = text(COL_THUMBNAIL),
        ingredients = gson.fromJson(text(COL_INGREDIENTS), INGREDIENT_LIST_TYPE),
        steps = gson.fromJson(text(COL_STEPS), STRING_LIST_TYPE),
        tags = text(COL_TAGS).orEmpty().split(",").filter { it.isNotBlank() },
        youtubeUrl = text(COL_YOUTUBE)
    )

    /** Reads a nullable text column by name. */
    private fun Cursor.text(column: String): String? =
        getColumnIndexOrThrow(column).let { index -> if (isNull(index)) null else getString(index) }

    private companion object {
        // Gson needs the full generic type to rebuild a List<Ingredient> (not just "List")
        val INGREDIENT_LIST_TYPE = object : TypeToken<List<Ingredient>>() {}.type
        val STRING_LIST_TYPE = object : TypeToken<List<String>>() {}.type
    }
}
