package com.example.coockly.ui.main

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.coockly.databinding.ActivityMainBinding

/**
 * Entry point of the app. It only hosts the main Fragment (declared in activity_main.xml);
 * in step 6 it will also hold the bottom navigation to switch to the notebook.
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
    }

    /** Keeps the content away from the status bar and the navigation bar. */
    private fun applySystemBarsPadding() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }
}
