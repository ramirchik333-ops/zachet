package com.example.recipefinder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.recipefinder.databinding.ItemRecipeBinding

class RecipeAdapter(private val onClick: (Recipe) -> Unit) :
    ListAdapter<Recipe, RecipeAdapter.Holder>(Diff) {

    fun submit(items: List<Recipe>) = submitList(items)

    inner class Holder(val binding: ItemRecipeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemRecipeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        holder.binding.recipeTitle.text = item.title
        holder.binding.recipeCalories.text =
            holder.itemView.context.getString(R.string.kcal_value, item.calories)
        holder.binding.recipeSummary.text = item.summary
        holder.binding.recipeMeta.text = holder.itemView.context.getString(
            R.string.list_meta, item.readyInMinutes, item.servings
        )
        holder.binding.recipeImage.setImageResource(
            if (item.localImage != 0) item.localImage else R.drawable.dish_pasta
        )
        if (item.imageUrl != null && item.localImage == 0) {
            Glide.with(holder.itemView).load(item.imageUrl).centerCrop().into(holder.binding.recipeImage)
        }
        holder.binding.root.setOnClickListener { onClick(item) }
        holder.binding.root.transitionName = "card_${item.id}"
    }

    private object Diff : DiffUtil.ItemCallback<Recipe>() {
        override fun areItemsTheSame(oldItem: Recipe, newItem: Recipe) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Recipe, newItem: Recipe) = oldItem == newItem
    }
}