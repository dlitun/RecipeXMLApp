package com.example.recipesapp.ui.recipes.recipe

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.recipesapp.R
import com.example.recipesapp.databinding.ItemIngredientBinding
import com.example.recipesapp.model.Ingredient

class IngredientsAdapter(
    dataSet: List<Ingredient> = emptyList()
) : RecyclerView.Adapter<IngredientsAdapter.ViewHolder>() {

    var dataSet: List<Ingredient> = dataSet
        set(value) {
            if (field == value) return
            field = value
            notifyDataSetChanged()
        }

    private var quantity = 1

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding: ItemIngredientBinding = ItemIngredientBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ingredient, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = dataSet[position]
        holder.binding.tvIngredientTitle.text = item.description
        val formattedQuantity = item.quantity.toBigDecimalOrNull()
            ?.multiply(quantity.toBigDecimal())
            ?.stripTrailingZeros()
            ?.toPlainString()
            ?: item.quantity
        holder.binding.tvIngredientAmount.text = "$formattedQuantity ${item.unitOfMeasure}"

        val resources = holder.itemView.resources
        val topPadding = if (position == 0) {
            resources.getDimensionPixelSize(R.dimen.spacing_12)
        } else {
            resources.getDimensionPixelSize(R.dimen.spacing_8)
        }
        val bottomPadding = if (position == dataSet.lastIndex) {
            resources.getDimensionPixelSize(R.dimen.spacing_12)
        } else {
            resources.getDimensionPixelSize(R.dimen.spacing_8)
        }

        holder.itemView.setPadding(
            holder.itemView.paddingLeft,
            topPadding,
            holder.itemView.paddingRight,
            bottomPadding
        )
    }

    fun updateIngredients(progress: Int) {
        if (quantity == progress) return
        quantity = progress
        if (itemCount > 0) {
            notifyItemRangeChanged(0, itemCount)
        }
    }

    override fun getItemCount(): Int = dataSet.size
}
