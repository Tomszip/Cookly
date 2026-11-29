package com.example.coockly.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.coockly.R
import com.example.coockly.data.model.Category
import com.example.coockly.data.model.MealSummary
import com.example.coockly.databinding.FragmentMealListBinding
import com.example.coockly.ui.detail.DetailActivity
import com.example.coockly.util.UiState
import com.example.coockly.util.ViewModelFactory
import com.example.coockly.util.applyTheme
import com.example.coockly.util.isDarkThemeActive
import com.google.android.material.chip.Chip

/**
 * Main screen (View in MVVM): only draws what the ViewModel says and forwards user actions
 * (chip taps, search text, search type).
 * All the decisions live in MealListViewModel.
 */
class MealListFragment : Fragment() {

    // The binding only exists between onCreateView and onDestroyView
    private var _binding: FragmentMealListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MealListViewModel by viewModels { ViewModelFactory(requireContext()) }
    private val adapter = MealAdapter { meal -> openDetail(meal) }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMealListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.recyclerMeals.adapter = adapter
        binding.buttonRetry.setOnClickListener { viewModel.retry() }
        setupSearchTypeToggle()
        setupThemeButton()
        setupSearchView()
        setupCategoryChips()
        observeViewModel()
    }

    /** Restores the saved type first (e.g. after rotation), then listens for changes. */
    private fun setupSearchTypeToggle() {
        val savedButton =
            if (viewModel.searchType == SearchType.INGREDIENT) R.id.buttonByIngredient else R.id.buttonByName
        binding.toggleSearchType.check(savedButton)
        updateSearchHint(viewModel.searchType)

        binding.toggleSearchType.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener // also fires for the button that got unchecked
            val type = if (checkedId == R.id.buttonByIngredient) SearchType.INGREDIENT else SearchType.NAME
            updateSearchHint(type)
            viewModel.onSearchTypeChanged(type)
        }
    }

    /**
     * Moon in light mode, sun in dark mode: the icon shows what you switch TO.
     * One tap: the ViewModel saves the opposite theme and the View applies it.
     * AppCompat recreates the screen, so this runs again and shows the other icon.
     */
    private fun setupThemeButton() {
        val isDark = requireContext().isDarkThemeActive()
        binding.buttonTheme.setIconResource(if (isDark) R.drawable.ic_sun else R.drawable.ic_moon)
        binding.buttonTheme.contentDescription =
            getString(if (isDark) R.string.theme_to_light else R.string.theme_to_dark)
        binding.buttonTheme.setOnClickListener {
            applyTheme(requireContext(), viewModel.toggleTheme(isDarkNow = isDark))
        }
    }

    /** Restores the saved text first, then sends every change to the ViewModel (real-time search). */
    private fun setupSearchView() {
        binding.searchView.setQuery(viewModel.currentQuery, false) // false = don't submit
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.onQueryChanged(newText.orEmpty())
                return true
            }

            override fun onQueryTextSubmit(query: String?): Boolean {
                binding.searchView.clearFocus() // the "search" key only hides the keyboard
                return true
            }
        })
    }

    private fun updateSearchHint(type: SearchType) {
        val hint = if (type == SearchType.INGREDIENT) R.string.search_hint_ingredient else R.string.search_hint_name
        binding.searchView.queryHint = getString(hint)
    }

    /** Forwards the chip the user checks to the ViewModel. */
    private fun setupCategoryChips() {
        binding.chipGroupCategories.setOnCheckedStateChangeListener { group, checkedIds ->
            val chip = checkedIds.firstOrNull()?.let { group.findViewById<Chip>(it) }
            if (chip != null) viewModel.onCategorySelected(chip.text.toString())
        }
    }

    /** viewLifecycleOwner: stops observing when the view is destroyed (avoids leaks). */
    private fun observeViewModel() {
        viewModel.categories.observe(viewLifecycleOwner) { categories -> showCategories(categories) }
        viewModel.uiState.observe(viewLifecycleOwner) { state -> render(state) }
        viewModel.isSearching.observe(viewLifecycleOwner) { searching ->
            binding.scrollCategories.isVisible = !searching // categories don't apply to a search
        }
    }

    /** One chip per category, created from the template item_category_chip.xml. */
    private fun showCategories(categories: List<Category>) {
        val group = binding.chipGroupCategories
        group.removeAllViews()
        categories.forEach { category ->
            val chip = layoutInflater.inflate(R.layout.item_category_chip, group, false) as Chip
            chip.id = View.generateViewId() // the ChipGroup needs a unique id per chip
            chip.text = category.name
            chip.isChecked = category.name == viewModel.selectedCategory // restored after rotation
            group.addView(chip)
        }
    }

    /** Shows exactly one of: progress, grid or message (the retry button only for errors). */
    private fun render(state: UiState<List<MealSummary>>) {
        binding.progressBar.isVisible = state is UiState.Loading
        binding.recyclerMeals.isVisible = state is UiState.Success
        binding.layoutMessage.isVisible = state is UiState.Empty || state is UiState.Error
        binding.buttonRetry.isVisible = state is UiState.Error // retrying "no results" changes nothing

        when (state) {
            is UiState.Success -> adapter.submitList(state.data) {
                binding.recyclerMeals.scrollToPosition(0) // a new list starts from the top
            }
            is UiState.Empty -> binding.textMessage.setText(state.messageRes)
            is UiState.Error -> binding.textMessage.setText(state.messageRes)
            UiState.Loading -> Unit
        }
    }

    /** Only the id travels to the detail: it downloads the complete recipe itself. */
    private fun openDetail(meal: MealSummary) {
        startActivity(DetailActivity.newIntent(requireContext(), meal.id))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.recyclerMeals.adapter = null // the adapter must not keep the old view alive
        _binding = null
    }
}
