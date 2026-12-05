package com.example.recipesapp.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction

@Dao
abstract class RecipesDao {
    @Query("SELECT * FROM cached_recipes WHERE categoryId = :categoryId ORDER BY position")
    abstract suspend fun getRecipes(categoryId: Int): List<CachedRecipe>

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
