package com.example.coockly

import android.app.Application
import com.example.coockly.data.local.PreferencesManager
import com.example.coockly.util.applyTheme

/**
 * Runs once when the app process starts, before any screen.
 * Applies the saved theme here so the first screen is already drawn with it (no light/dark flash).
 * Registered in the manifest with android:name.
 */
class CooklyApp : Application() {

    override fun onCreate() {
        super.onCreate()
        applyTheme(this, PreferencesManager(this).darkMode)
    }
}
