package com.example.coockly.ui.list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.coockly.R
import com.example.coockly.data.model.MealSummary
import com.example.coockly.databinding.ItemMealBinding
import com.squareup.picasso.Picasso

/**
 * Adapter pattern: turns a List<MealSummary> into cells of the RecyclerView.
 * ListAdapter + DiffUtil compare the old and new list and only redraw what changed.
 *
 * @param onClick what to do when a cell is tapped (the Fragment decides).
 */
class MealAdapter(
    private val onClick: (MealSummary) -> Unit
) : ListAdapter<MealSummary, MealAdapter.MealViewHolder>(DiffCallback) {

    /** Called only when the RecyclerView needs a new cell (a handful of times, not per item). */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MealViewHolder {
        val binding = ItemMealBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MealViewHolder(binding)
    }

    /** Called every time a cell shows a meal, including recycled cells while scrolling. */
    override fun onBindViewHolder(holder: MealViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /** Holds the views of one cell so they are looked up once and reused on every scroll. */
    inner class MealViewHolder(
        private val binding: ItemMealBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(meal: MealSummary) {
            binding.textName.text = meal.name
            binding.root.setOnClickListener { onClick(meal) }

            // A null url shows the placeholder; a failed download shows error()
            Picasso.get()
                .load(meal.thumbnailUrl)
                .placeholder(R.drawable.ic_meal_placeholder)
                .error(R.drawable.ic_meal_placeholder)
                .fit()          // resizes the photo to the ImageView size (less memory)
                .centerCrop()   // fills the cell, cutting the borders if needed
                .into(binding.imageMeal)
        }
    }

    /** Tells DiffUtil when two cells are the same meal and when its content changed. */
    private object DiffCallback : DiffUtil.ItemCallback<MealSummary>() {
        override fun areItemsTheSame(oldItem: MealSummary, newItem: MealSummary) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: MealSummary, newItem: MealSummary) = oldItem == newItem
    }
}
