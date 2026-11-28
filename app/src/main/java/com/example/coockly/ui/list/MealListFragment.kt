package com.example.coockly.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.coockly.R
import com.example.coockly.data.model.Category
import com.example.coockly.data.model.MealSummary
import com.example.coockly.databinding.FragmentMealListBinding
import com.example.coockly.util.UiState
import com.example.coockly.util.ViewModelFactory
import com.google.android.material.chip.Chip

/**
 * Main screen (View in MVVM): only draws what the ViewModel says and forwards user taps.
 * All the decisions live in MealListViewModel.
 */
class MealListFragment : Fragment() {

    // The binding only exists between onCreateView and onDestroyView
    private var _binding: FragmentMealListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MealListViewModel by viewModels { ViewModelFactory() }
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
        setupCategoryChips()
        observeViewModel()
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

    /** Shows exactly one of: progress, grid or error. */
    private fun render(state: UiState<List<MealSummary>>) {
        binding.progressBar.isVisible = state is UiState.Loading
        binding.recyclerMeals.isVisible = state is UiState.Success
        binding.layoutError.isVisible = state is UiState.Error

        when (state) {
            is UiState.Success -> adapter.submitList(state.data) {
                binding.recyclerMeals.scrollToPosition(0) // a new category starts from the top
            }
            is UiState.Error -> binding.textError.setText(state.messageRes)
            UiState.Loading -> Unit
        }
    }

    // TEMP (step 3): replaced by opening the Compose detail screen in step 5
    private fun openDetail(meal: MealSummary) {
        Toast.makeText(requireContext(), meal.name, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.recyclerMeals.adapter = null // the adapter must not keep the old view alive
        _binding = null
    }
}
