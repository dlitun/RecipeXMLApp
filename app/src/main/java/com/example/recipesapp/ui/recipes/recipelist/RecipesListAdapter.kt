package com.example.recipesapp.ui.recipes.recipelist

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.recipesapp.R
import com.example.recipesapp.data.recipeImageUrl
import com.example.recipesapp.databinding.ItemRecipeBinding
import com.example.recipesapp.model.Recipe
import com.example.recipesapp.ui.loadRecipeImage

class RecipesListAdapter(
	private val dataSet: List<Recipe>
) : RecyclerView.Adapter<RecipesListAdapter.ViewHolder>() {

	interface OnItemClickListener {
		fun onItemClick(recipeId: Int)
	}

	private var itemClickListener: OnItemClickListener? = null

	fun setOnItemClickListener(listener: OnItemClickListener) {
		itemClickListener = listener
	}

	class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
		val binding: ItemRecipeBinding = ItemRecipeBinding.bind(itemView)
	}

	override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
		val view = LayoutInflater.from(parent.context)
			.inflate(R.layout.item_recipe, parent, false)
		return ViewHolder(view)
	}

	override fun onBindViewHolder(holder: ViewHolder, position: Int) {
		val item = dataSet[position]

		holder.binding.tvRecipeTitle.text = item.title

		Glide.with(holder.binding.ivRecipe)
			.loadRecipeImage(recipeImageUrl(item.imageUrl), holder.binding.ivRecipe)

		holder.itemView.setOnClickListener {
			itemClickListener?.onItemClick(item.id)
		}
	}

	override fun getItemCount(): Int = dataSet.size
}

