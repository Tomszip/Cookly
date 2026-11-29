package com.example.coockly.ui.detail

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coockly.R
import com.example.coockly.data.model.Ingredient
import com.example.coockly.data.model.Meal
import com.example.coockly.ui.theme.CooklyTheme
import com.example.coockly.util.UiState

/**
 * Detail screen (requirement 6: Jetpack Compose).
 * Connects the ViewModel with the UI: turns its LiveData into Compose state.
 */
@Composable
fun DetailScreen(
    viewModel: DetailViewModel,
    onBack: () -> Unit,
    onOpenVideo: (String) -> Unit
) {
    // Every time a LiveData changes, Compose redraws (recomposes) what depends on it
    val state by viewModel.uiState.observeAsState(UiState.Loading)
    val isSaved by viewModel.isSaved.observeAsState(false)
    val message by viewModel.message.observeAsState()

    DetailContent(
        state = state,
        isSaved = isSaved,
        message = message,
        actions = DetailActions(
            onBack = onBack,
            onRetry = viewModel::retry,
            onToggleSaved = viewModel::onToggleSaved,
            onOpenVideo = onOpenVideo,
            onMessageShown = viewModel::onMessageShown
        )
    )
}

/** Everything the user can do on this screen, grouped so DetailContent doesn't take 6 lambdas. */
data class DetailActions(
    val onBack: () -> Unit,
    val onRetry: () -> Unit,
    val onToggleSaved: () -> Unit,
    val onOpenVideo: (String) -> Unit,
    val onMessageShown: () -> Unit
)

/**
 * Stateless version: it only receives data and callbacks (state hoisting).
 * That's why it can be previewed in Android Studio without a ViewModel or internet.
 */
@OptIn(ExperimentalMaterial3Api::class) // TopAppBar is still marked experimental
@Composable
fun DetailContent(
    state: UiState<Meal>,
    isSaved: Boolean,
    @StringRes message: Int?,
    actions: DetailActions
) {
    val snackbarHostState = remember { SnackbarHostState() } // survives recompositions
    val messageText = message?.let { stringResource(it) }

    // Runs when the message changes: shows the Snackbar, then tells the ViewModel it was shown
    LaunchedEffect(messageText) {
        if (messageText != null) {
            snackbarHostState.showSnackbar(messageText)
            actions.onMessageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                navigationIcon = {
                    IconButton(onClick = actions.onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding -> // space taken by the top bar and the system bars
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (state) {
                UiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is UiState.Success -> MealDetail(state.data, isSaved, actions)
                is UiState.Empty -> MessageWithRetry(state.messageRes, onRetry = null)
                is UiState.Error -> MessageWithRetry(state.messageRes, actions.onRetry)
            }
        }
    }
}

/**
 * The recipe itself. LazyColumn only composes the rows on screen,
 * like a RecyclerView but without Adapter or ViewHolder.
 */
@Composable
private fun MealDetail(meal: Meal, isSaved: Boolean, actions: DetailActions) {
    // API photos are square. In portrait the square fills the width; in landscape a full-width
    // square would be taller than the screen, so it's limited to 60% of the height and centered
    val windowSize = LocalWindowInfo.current.containerSize // in pixels
    val imageSize = with(LocalDensity.current) { // pixels -> dp
        minOf(windowSize.width, windowSize.height * 6 / 10).toDp()
    }

    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                MealImage(meal.thumbnailUrl, Modifier.size(imageSize))
            }
        }
        item { MealHeader(meal, isSaved, actions) }

        item { SectionTitle(stringResource(R.string.detail_ingredients, meal.ingredients.size)) }
        items(meal.ingredients) { ingredient -> IngredientRow(ingredient) }

        item { SectionTitle(stringResource(R.string.detail_steps)) }
        itemsIndexed(meal.steps) { index, step -> StepRow(number = index + 1, text = step) }
    }
}

/** Name, category / area labels, save button and video button (only if the recipe has one). */
@Composable
private fun MealHeader(meal: Meal, isSaved: Boolean, actions: DetailActions) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = meal.name, style = MaterialTheme.typography.headlineSmall)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            meal.category?.let { InfoLabel(stringResource(R.string.detail_category, it)) }
            meal.area?.let { InfoLabel(stringResource(R.string.detail_area, it)) }
        }

        SaveButton(isSaved, actions.onToggleSaved)

        meal.youtubeUrl?.let { url ->
            OutlinedButton(onClick = { actions.onOpenVideo(url) }) {
                Text(stringResource(R.string.detail_watch_video))
            }
        }
    }
}

/**
 * Filled bookmark + "Quitar" when saved, empty bookmark + "Guardar" when not.
 * Solid primary color: it's the main action of the screen.
 */
@Composable
private fun SaveButton(isSaved: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick) {
        Icon(
            painter = painterResource(if (isSaved) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border),
            contentDescription = null, // the text next to it already says it
            modifier = Modifier.size(ButtonDefaults.IconSize)
        )
        Text(
            text = stringResource(if (isSaved) R.string.detail_remove else R.string.detail_save),
            modifier = Modifier.padding(start = ButtonDefaults.IconSpacing)
        )
    }
}

/** Preview in Android Studio (Split / Design view) with sample data. */
@Preview(showBackground = true)
@Composable
private fun DetailContentPreview() {
    val sample = Meal(
        id = "52772",
        name = "Teriyaki Chicken Casserole",
        category = "Chicken",
        area = "Japanese",
        thumbnailUrl = null,
        ingredients = listOf(Ingredient("soy sauce", "3/4 cup"), Ingredient("water", "1/2 cup")),
        steps = listOf("Preheat oven to 350° F.", "Combine soy sauce, water and sugar."),
        tags = emptyList(),
        youtubeUrl = "https://www.youtube.com/watch?v=4aZr5hZXP_s"
    )
    CooklyTheme {
        DetailContent(
            state = UiState.Success(sample),
            isSaved = false,
            message = null,
            actions = DetailActions({}, {}, {}, {}, {})
        )
    }
}
