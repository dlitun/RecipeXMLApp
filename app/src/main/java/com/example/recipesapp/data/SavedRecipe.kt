package com.example.recipesapp.data

import androidx.room3.ColumnInfo
import androidx.room3.ColumnTypeConverters
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.example.recipesapp.model.Ingredient
import com.example.recipesapp.model.Recipe

@Entity(tableName = "saved_recipes")
@ColumnTypeConverters(RecipeCacheConverters::class)
data class SavedRecipe(
    @PrimaryKey val recipeId: Int,
    val title: String,
    val ingredients: List<Ingredient>,
    val method: List<String>,
    val imageUrl: String,
    @ColumnInfo(name = "isFavorite")
    val isFavorite: Boolean
) {
    constructor(recipe: Recipe, isFavorite: Boolean) : this(
        recipe.id, recipe.title, recipe.ingredients, recipe.method, recipe.imageUrl, isFavorite
    )

    fun toRecipe(): Recipe = Recipe(
        id = recipeId,
        title = title,
        ingredients = ingredients,
        method = method,
        imageUrl = imageUrl
    )
}
