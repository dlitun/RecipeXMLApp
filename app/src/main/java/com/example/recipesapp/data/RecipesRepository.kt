package com.example.recipesapp.data

import android.content.Context
import android.util.Log
import com.example.recipesapp.model.Category
import com.example.recipesapp.model.Recipe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import retrofit2.Call
import java.io.IOException
import kotlin.coroutines.resume
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecipesRepository @Inject constructor(
    private val apiService: RecipeApiService,
    private val categoriesDao: CategoriesDao,
    private val recipesDao: RecipesDao,
    @ApplicationContext private val applicationContext: Context
) {
    suspend fun getCategories(): List<Category>? = execute(apiService.getCategories())

    suspend fun getCategoriesFromCache(): List<Category> = categoriesDao.getCategories()

    suspend fun saveCategoriesToCache(categories: List<Category>) {
        categoriesDao.insertCategories(categories)
    }

    suspend fun getRecipesByCategoryId(categoryId: Int): List<Recipe>? =
        execute(apiService.getRecipesByCategoryId(categoryId))

    suspend fun getRecipesFromCache(categoryId: Int): List<Recipe> =
        recipesDao
            .getRecipes(categoryId)
            .map(CachedRecipe::toRecipe)

    suspend fun saveRecipesToCache(categoryId: Int, recipes: List<Recipe>) {
        val cachedRecipes = recipes.mapIndexed { position, recipe ->
            CachedRecipe(
                categoryId = categoryId,
                recipeId = recipe.id,
                position = position,
                title = recipe.title,
                ingredients = recipe.ingredients,
                method = recipe.method,
                imageUrl = recipe.imageUrl
            )
        }
        // Preserve any legacy favorites available in the old cache before replacing it.
        importCachedFavorites()
        recipesDao.replaceRecipes(categoryId, cachedRecipes)
    }

    suspend fun getRecipeById(recipeId: Int): Recipe? {
        val saved = recipesDao.findSavedRecipe(recipeId)
        if (saved?.isFavorite == true) return saved.toRecipe()

        val isLegacyFavorite = saved == null && recipeId in legacyFavoriteIds()
        val cached = recipesDao.findCachedRecipe(recipeId)?.toRecipe()
        val recipe = if (isLegacyFavorite && cached != null) {
            cached
        } else {
            execute(apiService.getRecipeById(recipeId)) ?: cached ?: saved?.toRecipe()
        }
        if (isLegacyFavorite && recipe?.id == recipeId) {
            recipesDao.importFavorite(SavedRecipe(recipe, isFavorite = true))
            removeLegacyFavoriteIds(setOf(recipeId))
        }
        return recipe
    }

    suspend fun isFavorite(recipeId: Int): Boolean =
        recipesDao.findSavedRecipe(recipeId)?.isFavorite == true

    suspend fun toggleFavorite(recipe: Recipe): Boolean =
        recipesDao.toggleFavorite(recipe)

    suspend fun getFavoriteRecipes(): List<Recipe> =
        recipesDao.getFavorites().map(SavedRecipe::toRecipe)

    suspend fun importCachedFavorites(): Set<Int> {
        val importedIds = mutableSetOf<Int>()
        val pendingIds = legacyFavoriteIds()
        for (id in pendingIds) {
            if (recipesDao.findSavedRecipe(id) == null) {
                val recipe = recipesDao.findCachedRecipe(id)?.toRecipe() ?: continue
                recipesDao.importFavorite(SavedRecipe(recipe, isFavorite = true))
            }
            importedIds.add(id)
        }
        removeLegacyFavoriteIds(importedIds)
        return pendingIds - importedIds
    }

    suspend fun downloadLegacyFavorites(pendingIds: Set<Int>): Boolean {
        if (pendingIds.isEmpty()) return true

        val recipes = execute(apiService.getRecipesByIds(pendingIds.joinToString(","))) ?: return false
        val importedIds = mutableSetOf<Int>()
        for (recipe in recipes) {
            if (recipe.id in pendingIds) {
                recipesDao.importFavorite(SavedRecipe(recipe, isFavorite = true))
                importedIds.add(recipe.id)
            }
        }
        removeLegacyFavoriteIds(importedIds)
        return importedIds.containsAll(pendingIds)
    }

    private suspend fun legacyFavoriteIds(): Set<Int> =
        withContext(Dispatchers.IO) { applicationContext.getLegacyFavoriteIds() }

    private suspend fun removeLegacyFavoriteIds(ids: Set<Int>) {
        if (ids.isNotEmpty()) {
            withContext(Dispatchers.IO) { applicationContext.removeLegacyFavoriteIds(ids) }
        }
    }

    private suspend fun <T> execute(call: Call<T>): T? =
        withContext(Dispatchers.IO) {
            suspendCancellableCoroutine { continuation ->
                continuation.invokeOnCancellation { call.cancel() }
                if (continuation.isActive) {
                    continuation.resume(executeBlocking(call))
                }
            }
        }

    private fun <T> executeBlocking(call: Call<T>): T? {
        try {
            val response = call.execute()
            if (response.isSuccessful) return response.body()

            response.errorBody()?.close()
            Log.e(TAG, "Запрос завершился с HTTP ${response.code()}")
        } catch (e: IOException) {
            if (!call.isCanceled) {
                Log.e(TAG, "Ошибка сети при запросе данных", e)
            }
        } catch (e: SerializationException) {
            Log.e(TAG, "Ошибка десериализации ответа", e)
        }
        return null
    }

    private companion object {
        const val TAG = "RecipesRepository"
    }
}
