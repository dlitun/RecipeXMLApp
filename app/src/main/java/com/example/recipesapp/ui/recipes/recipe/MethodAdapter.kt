package com.example.recipesapp.ui.recipes.recipe

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.recipesapp.R
import com.example.recipesapp.databinding.ItemMethodStepBinding

class MethodAdapter(
    dataSet: List<String> = emptyList()
) : RecyclerView.Adapter<MethodAdapter.ViewHolder>() {

    var dataSet: List<String> = dataSet
        set(value) {
            if (field == value) return
            field = value
            notifyDataSetChanged()
        }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding: ItemMethodStepBinding = ItemMethodStepBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_method_step, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.tvMethodStepNumber.text = "${position + 1}."
        holder.binding.tvMethodStepText.text = dataSet[position]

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

    override fun getItemCount(): Int = dataSet.size
}
