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
 * Material 3 theme for the Compose screens: colors and fonts.
 * It reads the same colors.xml as the XML screens, so the whole app has one palette.
 * colorResource() already picks values-night/colors.xml in dark mode.
 */
@Composable
fun CooklyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = brandColorScheme(isSystemInDarkTheme()),
        typography = CooklyTypography, // Type.kt
        content = content
    )
}

/**
 * Starts from Material's base light / dark scheme and replaces our brand colors.
 * copy() keeps every color we don't set (error, inverse surface...) from the base.
 */
@Composable
private fun brandColorScheme(isDark: Boolean): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    val background = colorResource(R.color.brand_background)
    val onBackground = colorResource(R.color.brand_on_background)

    return base.copy(
        primary = colorResource(R.color.brand_primary),
        onPrimary = colorResource(R.color.brand_on_primary),
        primaryContainer = colorResource(R.color.brand_primary_container),
        onPrimaryContainer = colorResource(R.color.brand_on_primary_container),
        secondaryContainer = colorResource(R.color.brand_secondary_container),
        onSecondaryContainer = colorResource(R.color.brand_on_secondary_container),
        background = background,
        onBackground = onBackground,
        surface = background,
        onSurface = onBackground,
        surfaceVariant = colorResource(R.color.brand_surface_variant),
        onSurfaceVariant = colorResource(R.color.brand_on_surface_variant),
        outline = colorResource(R.color.brand_outline),
        outlineVariant = colorResource(R.color.brand_outline_variant),
        surfaceContainerLowest = colorResource(R.color.brand_surface_container_lowest),
        surfaceContainerLow = colorResource(R.color.brand_surface_container_low),
        surfaceContainer = colorResource(R.color.brand_surface_container),
        surfaceContainerHigh = colorResource(R.color.brand_surface_container_high),
        surfaceContainerHighest = colorResource(R.color.brand_surface_container_highest)
    )
}
