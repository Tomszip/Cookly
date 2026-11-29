package com.example.coockly.data.local

import android.content.Context
import androidx.core.content.edit

/**
 * Small key-value settings stored with SharedPreferences (an XML file inside the app).
 * For now it only remembers the theme chosen with the moon / sun button.
 */
class PreferencesManager(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * true = dark, false = light, null = the user never chose: follow the phone's setting.
     * SharedPreferences can't store null, so "not saved" means null.
     */
    var darkMode: Boolean?
        get() = if (prefs.contains(KEY_DARK_MODE)) prefs.getBoolean(KEY_DARK_MODE, false) else null
        set(value) = prefs.edit {
            if (value == null) remove(KEY_DARK_MODE) else putBoolean(KEY_DARK_MODE, value)
        } // edit {} uses apply(): saves in the background, doesn't block the UI

    private companion object {
        const val PREFS_NAME = "cookly_prefs"
        const val KEY_DARK_MODE = "dark_mode"
    }
}
