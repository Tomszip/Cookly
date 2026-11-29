package com.example.coockly.ui.detail

import android.widget.ImageView
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.coockly.R
import com.example.coockly.data.model.Ingredient
import com.squareup.picasso.Picasso

/*
 * Small reusable pieces of the detail screen.
 * Each one only receives the data it draws: no ViewModel, no API.
 */

/**
 * Meal photo loaded with Picasso (requirement 7).
 * Picasso works with an ImageView, so AndroidView hosts a classic View inside Compose.
 */
@Composable
fun MealImage(url: String?, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.meal_image_description)

    // The Android Studio preview can't run Picasso: show the placeholder there
    if (LocalInspectionMode.current) {
        Image(
            painter = painterResource(R.drawable.ic_meal_placeholder),
            contentDescription = description,
            modifier = modifier
        )
        return
    }

    AndroidView(
        factory = { context -> // runs once: creates the ImageView
            ImageView(context).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                contentDescription = description
            }
        },
        update = { imageView -> // runs again if url changes
            Picasso.get()
                .load(url)
                .placeholder(R.drawable.ic_meal_placeholder)
                .error(R.drawable.ic_meal_placeholder)
                .into(imageView)
        },
        // CENTER_CROP enlarges the photo past the view edges: cut what doesn't fit
        modifier = modifier.clipToBounds()
    )
}

/** Small rounded label, e.g. the category or the area. */
@Composable
fun InfoLabel(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer, // text color follows: onPrimaryContainer
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp)
    )
}

/** One ingredient: name on the left, measure on the right. */
@Composable
fun IngredientRow(ingredient: Ingredient) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "• ${ingredient.name}",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f) // takes the remaining width, pushing the measure right
        )
        Text(
            text = ingredient.measure,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End
        )
    }
}

/** One step of the preparation, with its number inside a circle. */
@Composable
fun StepRow(number: Int, text: String) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = CircleShape,
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = number.toString(), style = MaterialTheme.typography.labelLarge)
            }
        }
        Text(text = text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    }
}

/**
 * Centered message for the Empty / Error states.
 * @param onRetry null hides the button (retrying wouldn't change anything).
 */
@Composable
fun MessageWithRetry(@StringRes messageRes: Int, onRetry: (() -> Unit)?) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(messageRes),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        if (onRetry != null) {
            Button(onClick = onRetry, modifier = Modifier.padding(top = 12.dp)) {
                Text(stringResource(R.string.retry))
            }
        }
    }
}
