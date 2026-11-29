package com.example.coockly.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.coockly.R

/*
 * Typography of the Compose screens: same rule as res/values/type.xml for the XML screens.
 * Fraunces (serif) for big titles, DM Sans for everything else. Sizes stay Material's defaults.
 */

/** Soft serif for titles. Only the 600 weight is bundled. */
val Fraunces = FontFamily(
    Font(R.font.fraunces_semibold, FontWeight.SemiBold)
)

/** Clean sans-serif for body text, buttons and labels. */
val DmSans = FontFamily(
    Font(R.font.dm_sans_regular, FontWeight.Normal),
    Font(R.font.dm_sans_medium, FontWeight.Medium),
    Font(R.font.dm_sans_bold, FontWeight.Bold)
)

private val base = Typography()

private fun TextStyle.titleFont() = copy(fontFamily = Fraunces, fontWeight = FontWeight.SemiBold)
private fun TextStyle.bodyFont() = copy(fontFamily = DmSans)

/** Material's 15 text styles with Cookly's fonts. */
val CooklyTypography = Typography(
    displayLarge = base.displayLarge.titleFont(),
    displayMedium = base.displayMedium.titleFont(),
    displaySmall = base.displaySmall.titleFont(),
    headlineLarge = base.headlineLarge.titleFont(),
    headlineMedium = base.headlineMedium.titleFont(),
    headlineSmall = base.headlineSmall.titleFont(),
    titleLarge = base.titleLarge.titleFont(),
    titleMedium = base.titleMedium.bodyFont(),
    titleSmall = base.titleSmall.bodyFont(),
    bodyLarge = base.bodyLarge.bodyFont(),
    bodyMedium = base.bodyMedium.bodyFont(),
    bodySmall = base.bodySmall.bodyFont(),
    labelLarge = base.labelLarge.bodyFont(),
    labelMedium = base.labelMedium.bodyFont(),
    labelSmall = base.labelSmall.bodyFont()
)
