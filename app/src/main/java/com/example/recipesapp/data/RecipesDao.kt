package com.example.recipesapp.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.example.recipesapp.model.Recipe

@Dao
abstract class RecipesDao {
    @Query("SELECT * FROM cached_recipes WHERE categoryId = :categoryId ORDER BY position")
    abstract suspend fun getRecipes(categoryId: Int): List<CachedRecipe>

    @Query("SELECT * FROM cached_recipes WHERE recipeId = :recipeId ORDER BY categoryId LIMIT 1")
    abstract suspend fun findCachedRecipe(recipeId: Int): CachedRecipe?

    @Query("SELECT * FROM saved_recipes WHERE recipeId = :recipeId")
    abstract suspend fun findSavedRecipe(recipeId: Int): SavedRecipe?

    @Query("SELECT * FROM saved_recipes WHERE isFavorite = 1 ORDER BY recipeId")
    abstract suspend fun getFavorites(): List<SavedRecipe>

    // A row with isFavorite = false also prevents a previously started import from restoring it.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun importFavorite(recipe: SavedRecipe)

    @Upsert
    protected abstract suspend fun saveRecipe(recipe: SavedRecipe)

    @Transaction
    open suspend fun toggleFavorite(recipe: Recipe): Boolean {
        val isFavorite = findSavedRecipe(recipe.id)?.isFavorite != true
        saveRecipe(SavedRecipe(recipe, isFavorite))
        return isFavorite
    }

    @Query("DELETE FROM cached_recipes WHERE categoryId = :categoryId")
    protected abstract suspend fun deleteRecipes(categoryId: Int)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun insertRecipes(recipes: List<CachedRecipe>)

    @Transaction
    open suspend fun replaceRecipes(categoryId: Int, recipes: List<CachedRecipe>) {
        deleteRecipes(categoryId)
        insertRecipes(recipes)
    }
}
