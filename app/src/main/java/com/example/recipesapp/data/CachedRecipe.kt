package com.example.recipesapp.data

import androidx.room3.Entity
import androidx.room3.ColumnTypeConverters
import com.example.recipesapp.model.Ingredient
import com.example.recipesapp.model.Recipe

@Entity(tableName = "cached_recipes", primaryKeys = ["categoryId", "recipeId"])
@ColumnTypeConverters(RecipeCacheConverters::class)
data class CachedRecipe(
    val categoryId: Int,
    val recipeId: Int,
    val position: Int,
    val title: String,
    val ingredients: List<Ingredient>,
    val method: List<String>,
    val imageUrl: String
) {
    fun toRecipe(): Recipe = Recipe(
        id = recipeId,
        title = title,
        ingredients = ingredients,
        method = method,
        imageUrl = imageUrl
    )
}
