package com.example.coockly.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.example.coockly.R

/**
 * Material 3 theme for the Compose screens.
 * It reads the same colors.xml as the XML screens, so the whole app has one palette.
 * colorResource() already picks values-night/colors.xml in dark mode.
 */
@Composable
fun CooklyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = brandColorScheme(isSystemInDarkTheme()),
        content = content
    )
}

@Composable
private fun brandColorScheme(isDark: Boolean): ColorScheme {
    val primary = colorResource(R.color.brand_primary)
    val onPrimary = colorResource(R.color.brand_on_primary)
    val primaryContainer = colorResource(R.color.brand_primary_container)
    val onPrimaryContainer = colorResource(R.color.brand_on_primary_container)
    val secondaryContainer = colorResource(R.color.brand_secondary_container)
    val onSecondaryContainer = colorResource(R.color.brand_on_secondary_container)

    // The base schemes give the rest of the colors (background, surface, text...)
    return if (isDark) {
        darkColorScheme(
            primary = primary, onPrimary = onPrimary,
            primaryContainer = primaryContainer, onPrimaryContainer = onPrimaryContainer,
            secondaryContainer = secondaryContainer, onSecondaryContainer = onSecondaryContainer
        )
    } else {
        lightColorScheme(
            primary = primary, onPrimary = onPrimary,
            primaryContainer = primaryContainer, onPrimaryContainer = onPrimaryContainer,
            secondaryContainer = secondaryContainer, onSecondaryContainer = onSecondaryContainer
        )
    }
}
