package com.example.coockly.util

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate

/**
 * Switches the whole app between light and dark (null = follow the phone).
 *
 * 1. AppCompat recreates the open screens so they are drawn again with the other colors;
 *    their ViewModels survive, so no data is downloaded again.
 * 2. Android 12+: the system splash is drawn by Android BEFORE the app starts, so it can't read
 *    our preferences. setApplicationNightMode() tells the system the theme of this app,
 *    and it remembers it: the next launch the splash already comes out with the right colors.
 */
fun applyTheme(context: Context, darkMode: Boolean?) {
    AppCompatDelegate.setDefaultNightMode(
        when (darkMode) {
            true -> AppCompatDelegate.MODE_NIGHT_YES
            false -> AppCompatDelegate.MODE_NIGHT_NO
            null -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { // Android 12 (API 31)
        context.getSystemService(UiModeManager::class.java).setApplicationNightMode(
            when (darkMode) {
                true -> UiModeManager.MODE_NIGHT_YES
                false -> UiModeManager.MODE_NIGHT_NO
                null -> UiModeManager.MODE_NIGHT_AUTO // follow the phone
            }
        )
    }
}

/** true if the screen is drawn in dark mode right now (chosen by the user or by the phone). */
fun Context.isDarkThemeActive(): Boolean =
    (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
