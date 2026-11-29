package com.example.coockly.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    // Every time the LiveData changes, Compose redraws (recomposes) what depends on "state"
    val state by viewModel.uiState.observeAsState(UiState.Loading)
    DetailContent(state, onBack, onRetry = viewModel::retry, onOpenVideo)
}

/**
 * Stateless version: it only receives data and callbacks (state hoisting).
 * That's why it can be previewed in Android Studio without a ViewModel or internet.
 */
@OptIn(ExperimentalMaterial3Api::class) // TopAppBar is still marked experimental
@Composable
fun DetailContent(
    state: UiState<Meal>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onOpenVideo: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { innerPadding -> // space taken by the top bar and the system bars
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (state) {
                UiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is UiState.Success -> MealDetail(state.data, onOpenVideo)
                is UiState.Empty -> MessageWithRetry(state.messageRes, onRetry = null)
                is UiState.Error -> MessageWithRetry(state.messageRes, onRetry)
            }
        }
    }
}

/**
 * The recipe itself. LazyColumn only composes the rows on screen,
 * like a RecyclerView but without Adapter or ViewHolder.
 */
@Composable
private fun MealDetail(meal: Meal, onOpenVideo: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            // API photos are square: aspectRatio keeps them without distortion
            MealImage(meal.thumbnailUrl, Modifier.fillMaxWidth().aspectRatio(1f))
        }
        item { MealHeader(meal, onOpenVideo) }

        item { SectionTitle(stringResource(R.string.detail_ingredients, meal.ingredients.size)) }
        items(meal.ingredients) { ingredient -> IngredientRow(ingredient) }

        item { SectionTitle(stringResource(R.string.detail_steps)) }
        itemsIndexed(meal.steps) { index, step -> StepRow(number = index + 1, text = step) }
    }
}

/** Name, category / area labels and the video button (only if the recipe has one). */
@Composable
private fun MealHeader(meal: Meal, onOpenVideo: (String) -> Unit) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = meal.name, style = MaterialTheme.typography.headlineSmall)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            meal.category?.let { InfoLabel(stringResource(R.string.detail_category, it)) }
            meal.area?.let { InfoLabel(stringResource(R.string.detail_area, it)) }
        }

        meal.youtubeUrl?.let { url ->
            OutlinedButton(onClick = { onOpenVideo(url) }) {
                Text(stringResource(R.string.detail_watch_video))
            }
        }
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
        DetailContent(UiState.Success(sample), onBack = {}, onRetry = {}, onOpenVideo = {})
    }
}
