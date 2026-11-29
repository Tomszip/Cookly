package com.example.coockly.ui.welcome

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.coockly.R
import com.example.coockly.ui.theme.CooklyTheme
import kotlinx.coroutines.delay

/** Total time on screen, including the animation. */
private const val WELCOME_DURATION_MILLIS = 1800L
private const val ANIMATION_MILLIS = 800

/**
 * Size of the logo inside the system splash: Android draws the splash icon on a 288 dp canvas
 * and splash_logo.png uses 52% of it. Same size here, so the change of screen isn't noticed.
 */
private val SPLASH_LOGO_SIZE = 150.dp

/**
 * Full-screen welcome shown right after the system splash.
 * The first frame matches the splash (same background, same centered logo),
 * so the change of screen isn't noticed: then the logo rises and the name appears.
 *
 * @param onFinished called once, when the welcome time is over.
 */
@Composable
fun WelcomeScreen(onFinished: () -> Unit) {
    var started by remember { mutableStateOf(false) }

    // Runs once when the screen appears: starts the animation, waits, then leaves
    LaunchedEffect(Unit) {
        started = true
        delay(WELCOME_DURATION_MILLIS)
        onFinished()
    }

    // 0 -> 1 in 800 ms. Every animated value (position, opacity, size) derives from it
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(ANIMATION_MILLIS, easing = FastOutSlowInEasing),
        label = "welcome"
    )
    // The text starts appearing when the logo is already halfway up
    val textProgress = ((progress - 0.4f) / 0.6f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.splash_background)),
        contentAlignment = Alignment.Center
    ) {
        DecorativeShapes(progress)

        // Same size and position as the logo of the system splash, then it moves up.
        // offset { } (lambda) only moves the element on each frame, without recomposing everything
        Image(
            painter = painterResource(R.drawable.logo_cookly),
            contentDescription = null, // decorative: the name below says what it is
            modifier = Modifier
                .size(SPLASH_LOGO_SIZE)
                .offset { IntOffset(0, (-80 * progress).dp.roundToPx()) }
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .offset { IntOffset(0, (80 + 16 * (1 - textProgress)).dp.roundToPx()) } // slides up while it appears
                .alpha(textProgress)
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayMedium, // Fraunces, same as the app header
                color = colorResource(R.color.splash_title)
            )
            Text(
                text = stringResource(R.string.welcome_tagline),
                style = MaterialTheme.typography.titleMedium,
                color = colorResource(R.color.splash_subtitle)
            )
        }

        Text(
            text = stringResource(R.string.welcome_powered_by),
            style = MaterialTheme.typography.labelMedium,
            color = colorResource(R.color.splash_subtitle),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
                .alpha(textProgress)
        )
    }
}

/**
 * Two large soft circles that grow from the corners and fill the screen around the logo.
 * Canvas draws with coordinates relative to the screen size, so it adapts to any phone.
 */
@Composable
private fun DecorativeShapes(progress: Float) {
    val aqua = colorResource(R.color.splash_shape_aqua)
    val lime = colorResource(R.color.splash_shape_lime)

    Canvas(modifier = Modifier.fillMaxSize().alpha(progress)) {
        val grow = 0.6f + 0.4f * progress // 60% -> 100% of their final size
        drawCircle(
            color = aqua,
            radius = size.width * 0.75f * grow,
            center = Offset(size.width * 1.05f, size.height * 0.05f) // top-right corner
        )
        drawCircle(
            color = lime,
            radius = size.width * 0.6f * grow,
            center = Offset(-size.width * 0.1f, size.height * 0.95f) // bottom-left corner
        )
    }
}

@Preview(showBackground = true, heightDp = 640)
@Composable
private fun WelcomeScreenPreview() {
    CooklyTheme { WelcomeScreen(onFinished = {}) }
}
