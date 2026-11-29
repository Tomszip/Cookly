package com.example.coockly.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Creates and upgrades the local SQLite database (requirement 4).
 * One table, saved_meals, with every field the detail shows, so a saved recipe works offline.
 * Private constructor + getInstance(): one connection for the whole app (Singleton).
 */
class CooklyDbHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    /** Runs only the first time, when the database file doesn't exist yet. */
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREATE_SAVED_MEALS_TABLE)
    }

    /** Runs when DB_VERSION goes up. No migrations yet: the table is rebuilt. */
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SAVED_MEALS")
        onCreate(db)
    }

    companion object {
        @Volatile // every thread always sees the latest value
        private var instance: CooklyDbHelper? = null

        /** synchronized: two threads can't create two instances at the same time. */
        fun getInstance(context: Context): CooklyDbHelper =
            instance ?: synchronized(this) {
                instance ?: CooklyDbHelper(context.applicationContext).also { instance = it }
            }

        private const val DB_NAME = "cookly.db"
        private const val DB_VERSION = 1

        const val TABLE_SAVED_MEALS = "saved_meals"
        const val COL_ID = "id"
        const val COL_NAME = "name"
        const val COL_CATEGORY = "category"
        const val COL_AREA = "area"
        const val COL_THUMBNAIL = "thumbnail_url"
        const val COL_INGREDIENTS = "ingredients_json" // list saved as JSON text
        const val COL_STEPS = "steps_json"             // list saved as JSON text
        const val COL_TAGS = "tags"                    // "Meat,Casserole"
        const val COL_YOUTUBE = "youtube_url"
        const val COL_SAVED_AT = "saved_at"            // millis, newest first in the notebook

        private const val CREATE_SAVED_MEALS_TABLE = """
            CREATE TABLE $TABLE_SAVED_MEALS (
                $COL_ID TEXT PRIMARY KEY,
                $COL_NAME TEXT NOT NULL,
                $COL_CATEGORY TEXT,
                $COL_AREA TEXT,
                $COL_THUMBNAIL TEXT,
                $COL_INGREDIENTS TEXT NOT NULL,
                $COL_STEPS TEXT NOT NULL,
                $COL_TAGS TEXT,
                $COL_YOUTUBE TEXT,
                $COL_SAVED_AT INTEGER NOT NULL
            )
        """
    }
}
