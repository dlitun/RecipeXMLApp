package com.example.recipesapp.data

import android.content.Context
import android.util.Log
import com.example.recipesapp.model.Category
import com.example.recipesapp.model.Recipe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

class RecipesRepository {
    suspend fun getCategories(): List<Category>? = execute(apiService.getCategories())

    suspend fun getCategoriesFromCache(context: Context): List<Category> =
        RecipesDatabase.getInstance(context).categoriesDao().getCategories()

    suspend fun saveCategoriesToCache(context: Context, categories: List<Category>) {
        RecipesDatabase.getInstance(context).categoriesDao().insertCategories(categories)
    }

    suspend fun getRecipesByCategoryId(categoryId: Int): List<Recipe>? =
        execute(apiService.getRecipesByCategoryId(categoryId))

    suspend fun getRecipesFromCache(context: Context, categoryId: Int): List<Recipe> =
        RecipesDatabase.getInstance(context).recipesDao()
            .getRecipes(categoryId)
            .map(CachedRecipe::toRecipe)

    suspend fun saveRecipesToCache(context: Context, categoryId: Int, recipes: List<Recipe>) {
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
        importCachedFavorites(context)
        RecipesDatabase.getInstance(context).recipesDao().replaceRecipes(categoryId, cachedRecipes)
    }

    suspend fun getRecipeById(context: Context, recipeId: Int): Recipe? {
        val dao = RecipesDatabase.getInstance(context).recipesDao()
        val saved = dao.findSavedRecipe(recipeId)
        if (saved?.isFavorite == true) return saved.toRecipe()

        val isLegacyFavorite = saved == null && recipeId in legacyFavoriteIds(context)
        val cached = dao.findCachedRecipe(recipeId)?.toRecipe()
        val recipe = if (isLegacyFavorite && cached != null) {
            cached
        } else {
            execute(apiService.getRecipeById(recipeId)) ?: cached ?: saved?.toRecipe()
        }
        if (isLegacyFavorite && recipe?.id == recipeId) {
            dao.importFavorite(SavedRecipe(recipe, isFavorite = true))
            removeLegacyFavoriteIds(context, setOf(recipeId))
        }
        return recipe
    }

    suspend fun isFavorite(context: Context, recipeId: Int): Boolean =
        RecipesDatabase.getInstance(context).recipesDao().findSavedRecipe(recipeId)?.isFavorite == true

    suspend fun toggleFavorite(context: Context, recipe: Recipe): Boolean =
        RecipesDatabase.getInstance(context).recipesDao().toggleFavorite(recipe)

    suspend fun getFavoriteRecipes(context: Context): List<Recipe> =
        RecipesDatabase.getInstance(context).recipesDao().getFavorites().map(SavedRecipe::toRecipe)

    suspend fun importCachedFavorites(context: Context): Set<Int> {
        val dao = RecipesDatabase.getInstance(context).recipesDao()
        val importedIds = mutableSetOf<Int>()
        val pendingIds = legacyFavoriteIds(context)
        for (id in pendingIds) {
            if (dao.findSavedRecipe(id) == null) {
                val recipe = dao.findCachedRecipe(id)?.toRecipe() ?: continue
                dao.importFavorite(SavedRecipe(recipe, isFavorite = true))
            }
            importedIds.add(id)
        }
        removeLegacyFavoriteIds(context, importedIds)
        return pendingIds - importedIds
    }

    suspend fun downloadLegacyFavorites(context: Context, pendingIds: Set<Int>): Boolean {
        if (pendingIds.isEmpty()) return true

        val dao = RecipesDatabase.getInstance(context).recipesDao()
        val recipes = execute(apiService.getRecipesByIds(pendingIds.joinToString(","))) ?: return false
        val importedIds = mutableSetOf<Int>()
        for (recipe in recipes) {
            if (recipe.id in pendingIds) {
                dao.importFavorite(SavedRecipe(recipe, isFavorite = true))
                importedIds.add(recipe.id)
            }
        }
        removeLegacyFavoriteIds(context, importedIds)
        return importedIds.containsAll(pendingIds)
    }

    private suspend fun legacyFavoriteIds(context: Context): Set<Int> =
        withContext(Dispatchers.IO) { context.getLegacyFavoriteIds() }

    private suspend fun removeLegacyFavoriteIds(context: Context, ids: Set<Int>) {
        if (ids.isNotEmpty()) {
            withContext(Dispatchers.IO) { context.removeLegacyFavoriteIds(ids) }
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
        const val BASE_URL = "https://recipes.aisprints.ru/api/"
        const val REQUEST_TIMEOUT_MS = 10_000L

        val apiService: RecipeApiService by lazy {
            val httpClient = OkHttpClient.Builder()
                .connectTimeout(REQUEST_TIMEOUT_MS, TimeUnit.MILLISECONDS)
                .readTimeout(REQUEST_TIMEOUT_MS, TimeUnit.MILLISECONDS)
                .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
                .build()
            val json = Json { ignoreUnknownKeys = true }

            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(httpClient)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(RecipeApiService::class.java)
        }
    }
}
