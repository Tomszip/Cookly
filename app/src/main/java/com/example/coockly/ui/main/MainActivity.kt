package com.example.coockly.ui.main

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.coockly.R
import com.example.coockly.databinding.ActivityMainBinding
import com.example.coockly.ui.list.MealListFragment
import com.example.coockly.ui.notebook.NotebookFragment

/**
 * Base structure of the app: a container for the two tabs and the bottom navigation.
 * Both Fragments are added once and then shown / hidden, so switching tabs
 * keeps the list and the search instead of calling the API again.
 */
class MainActivity : AppCompatActivity() {

    // ViewBinding: a generated class with a typed reference to every view of activity_main.xml
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarsPadding()

        // After a rotation the FragmentManager restores both fragments (and which one is hidden)
        if (savedInstanceState == null) addTabs()

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            showTab(if (item.itemId == R.id.navNotebook) TAG_NOTEBOOK else TAG_RECIPES)
            true // true = mark the tapped item as selected
        }
    }

    private fun addTabs() {
        val notebook = NotebookFragment()
        supportFragmentManager.beginTransaction()
            .add(R.id.fragmentContainer, MealListFragment(), TAG_RECIPES)
            .add(R.id.fragmentContainer, notebook, TAG_NOTEBOOK)
            .hide(notebook) // the app opens on the recipes tab
            .commit()
    }

    private fun showTab(tagToShow: String) {
        val tagToHide = if (tagToShow == TAG_NOTEBOOK) TAG_RECIPES else TAG_NOTEBOOK
        val toShow = supportFragmentManager.findFragmentByTag(tagToShow) ?: return
        val toHide = supportFragmentManager.findFragmentByTag(tagToHide) ?: return
        supportFragmentManager.beginTransaction().show(toShow).hide(toHide).commit()
    }

    /**
     * Keeps the content away from the status bar.
     * The bottom inset (navigation bar) is handled by BottomNavigationView itself.
     */
    private fun applySystemBarsPadding() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, 0)
            insets
        }
    }

    private companion object {
        const val TAG_RECIPES = "recipes"
        const val TAG_NOTEBOOK = "notebook"
    }
}
