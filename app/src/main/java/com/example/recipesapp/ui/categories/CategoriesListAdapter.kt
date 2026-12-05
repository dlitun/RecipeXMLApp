package com.example.recipesapp.ui.categories

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.recipesapp.R
import com.example.recipesapp.data.recipeImageUrl
import com.example.recipesapp.databinding.ItemCategoryBinding
import com.example.recipesapp.model.Category
import com.example.recipesapp.ui.loadRecipeImage

class CategoriesListAdapter(
    private val dataSet: List<Category>
) : RecyclerView.Adapter<CategoriesListAdapter.ViewHolder>() {

    interface OnItemClickListener {
        fun onItemClick(categoryId: Int)
    }

    private var itemClickListener: OnItemClickListener? = null

    fun setOnItemClickListener(listener: OnItemClickListener) {
        itemClickListener = listener
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding: ItemCategoryBinding = ItemCategoryBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = dataSet[position]

        holder.binding.tvCategoryTitle.text = item.title
        holder.binding.tvCategoryDescription.text = item.description

        Glide.with(holder.binding.ivCategory)
            .loadRecipeImage(recipeImageUrl(item.imageUrl), holder.binding.ivCategory)

        holder.itemView.setOnClickListener {
            itemClickListener?.onItemClick(item.id)
        }
    }

    override fun getItemCount(): Int = dataSet.size
}
