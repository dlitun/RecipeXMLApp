package com.example.recipesapp.di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.recipesapp.data.RecipeApiService
import com.example.recipesapp.data.RecipesDatabase
import com.example.recipesapp.data.RecipesRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    private val applicationContext = context.applicationContext

    val recipesRepository: RecipesRepository by lazy {
        val httpClient = OkHttpClient.Builder()
            .connectTimeout(REQUEST_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .readTimeout(REQUEST_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .build()
        val json = Json { ignoreUnknownKeys = true }
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        val apiService = retrofit.create(RecipeApiService::class.java)

        val database = Room.databaseBuilder<RecipesDatabase>(applicationContext, "recipes.db")
            .setDriver(AndroidSQLiteDriver())
            .addMigrations(RecipesDatabase.MIGRATION_1_2, RecipesDatabase.MIGRATION_2_3)
            .build()

        RecipesRepository(
            apiService = apiService,
            categoriesDao = database.categoriesDao(),
            recipesDao = database.recipesDao(),
            applicationContext = applicationContext
        )
    }

    private companion object {
        const val BASE_URL = "https://recipes.aisprints.ru/api/"
        const val REQUEST_TIMEOUT_MS = 10_000L
    }
}
