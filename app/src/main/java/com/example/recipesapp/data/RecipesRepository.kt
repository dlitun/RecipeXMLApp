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
        RecipesDatabase.getInstance(context).recipesDao().replaceRecipes(categoryId, cachedRecipes)
    }

    suspend fun getRecipeById(recipeId: Int): Recipe? = execute(apiService.getRecipeById(recipeId))

    suspend fun getRecipesByIds(ids: Set<Int>): List<Recipe>? {
        if (ids.isEmpty()) return emptyList()

        return execute(apiService.getRecipesByIds(ids.joinToString(",")))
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
