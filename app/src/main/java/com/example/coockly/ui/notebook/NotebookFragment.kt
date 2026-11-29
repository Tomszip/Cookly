package com.example.coockly.ui.notebook

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.coockly.data.model.MealSummary
import com.example.coockly.databinding.FragmentNotebookBinding
import com.example.coockly.ui.detail.DetailActivity
import com.example.coockly.ui.list.MealAdapter
import com.example.coockly.util.UiState
import com.example.coockly.util.ViewModelFactory

/**
 * "Mi libreta" tab: grid of the recipes saved in SQLite.
 * Reuses MealAdapter from the main list (same cells, same click behaviour).
 */
class NotebookFragment : Fragment() {

    // The binding only exists between onCreateView and onDestroyView
    private var _binding: FragmentNotebookBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NotebookViewModel by viewModels { ViewModelFactory(requireContext()) }
    private val adapter = MealAdapter { meal -> openDetail(meal) }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotebookBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.recyclerMeals.adapter = adapter
        viewModel.uiState.observe(viewLifecycleOwner) { state -> render(state) }
    }

    /** Coming back from the detail screen: the user may have saved or removed a recipe. */
    override fun onResume() {
        super.onResume()
        if (!isHidden) viewModel.load()
    }

    /** MainActivity shows / hides the tabs: refresh every time this one appears. */
    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) viewModel.load()
    }

    /** Shows exactly one of: progress, grid or message. */
    private fun render(state: UiState<List<MealSummary>>) {
        binding.progressBar.isVisible = state is UiState.Loading
        binding.recyclerMeals.isVisible = state is UiState.Success
        binding.textMessage.isVisible = state is UiState.Empty || state is UiState.Error

        when (state) {
            is UiState.Success -> adapter.submitList(state.data)
            is UiState.Empty -> binding.textMessage.setText(state.messageRes)
            is UiState.Error -> binding.textMessage.setText(state.messageRes)
            UiState.Loading -> Unit
        }
    }

    private fun openDetail(meal: MealSummary) {
        startActivity(DetailActivity.newIntent(requireContext(), meal.id))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.recyclerMeals.adapter = null // the adapter must not keep the old view alive
        _binding = null
    }
}
