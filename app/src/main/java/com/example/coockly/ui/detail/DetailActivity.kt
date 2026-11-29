package com.example.coockly.ui.detail

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import com.example.coockly.R
import com.example.coockly.ui.theme.CooklyTheme
import com.example.coockly.util.ViewModelFactory

/**
 * Hosts the Jetpack Compose detail screen.
 * It receives only the meal id; the ViewModel downloads the complete recipe.
 */
class DetailActivity : AppCompatActivity() {

    private val viewModel: DetailViewModel by viewModels { ViewModelFactory(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val mealId = intent.getStringExtra(EXTRA_MEAL_ID)
        if (mealId == null) { // should never happen, but never crash because of it
            finish()
            return
        }
        viewModel.load(mealId)

        // setContent replaces setContentView: the UI is a @Composable instead of an XML layout
        setContent {
            CooklyTheme {
                DetailScreen(viewModel, onBack = ::finish, onOpenVideo = ::openVideo)
            }
        }
    }

    /** Opens the YouTube app or the browser. Without a suitable app, a message instead of a crash. */
    private fun openVideo(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_no_app, Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val EXTRA_MEAL_ID = "extra_meal_id"

        /** The only way to open this screen, so nobody forgets the required extra. */
        fun newIntent(context: Context, mealId: String): Intent =
            Intent(context, DetailActivity::class.java).putExtra(EXTRA_MEAL_ID, mealId)
    }
}
