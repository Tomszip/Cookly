package com.example.coockly.ui.welcome

import android.app.ActivityOptions
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.coockly.ui.main.MainActivity
import com.example.coockly.ui.theme.CooklyTheme

/**
 * Entry point of the app (LAUNCHER in the manifest).
 * 1. The system splash (Theme.Coockly.Starting) shows the round logo while the app starts.
 * 2. Then this screen shows the full-screen welcome in Compose.
 * 3. When it ends, it opens MainActivity and closes itself.
 */
class WelcomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Before super.onCreate: shows the system splash, then switches to postSplashScreenTheme
        installSplashScreen()
        super.onCreate(savedInstanceState)

        // Status / navigation bar icons follow the theme: dark icons in light mode, light in dark mode
        enableEdgeToEdge()

        setContent {
            CooklyTheme {
                WelcomeScreen(onFinished = ::openMainScreen)
            }
        }
    }

    private fun openMainScreen() {
        val fade = ActivityOptions.makeCustomAnimation(this, android.R.anim.fade_in, android.R.anim.fade_out)
        startActivity(Intent(this, MainActivity::class.java), fade.toBundle())
        finish() // "back" from the main screen closes the app instead of returning here
    }
}
