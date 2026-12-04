package com.example.recipesapp.ui

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import com.example.recipesapp.R
import com.example.recipesapp.databinding.ActivityMainBinding
import com.example.recipesapp.model.Category
import com.example.recipesapp.model.Recipe
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import java.io.IOException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private val threadPool = Executors.newFixedThreadPool(10)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(REQUEST_TIMEOUT_MS, TimeUnit.MILLISECONDS)
        .readTimeout(REQUEST_TIMEOUT_MS, TimeUnit.MILLISECONDS)
        .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
        .build()

    private var _binding: ActivityMainBinding? = null
    private val binding
        get() = _binding ?: error("ActivityMainBinding is null")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "Метод onCreate() выполняется на потоке: ${Thread.currentThread().name}")
        threadPool.execute {
            Log.d(TAG, "Выполняю запрос на потоке: ${Thread.currentThread().name}")
            try {
                val categories = requestCategories()
                for (category in categories) {
                    threadPool.execute { requestRecipes(category.id) }
                }
            } finally {
                threadPool.shutdown()
            }
        }

        enableEdgeToEdge()

        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHost.navController

        binding.btnCategories.setOnClickListener {
            if (navController.currentDestination?.id == R.id.favoritesFragment) {
                navController.navigate(R.id.action_favoritesFragment_to_categoriesListFragment)
            } else {
                navigateToSection(navController, R.id.categoriesListFragment)
            }
        }
        binding.btnFavorites.setOnClickListener {
            if (navController.currentDestination?.id == R.id.categoriesListFragment) {
                navController.navigate(R.id.action_categoriesListFragment_to_favoritesFragment)
            } else {
                navigateToSection(navController, R.id.favoritesFragment)
            }
        }
    }

    private fun requestCategories(): List<Category> {
        try {
            val request = Request.Builder().url(CATEGORIES_URL).build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "Запрос категорий завершился с HTTP ${response.code}")
                    return emptyList()
                }

                val body = response.body?.string().orEmpty()
                return apiJson.decodeFromString<List<Category>>(body)
            }
        } catch (e: IOException) {
            Log.e(TAG, "Ошибка запроса категорий", e)
        } catch (e: SerializationException) {
            Log.e(TAG, "Ошибка десериализации категорий", e)
        }
        return emptyList()
    }

    private fun requestRecipes(categoryId: Int) {
        try {
            val request = Request.Builder().url("$CATEGORIES_URL/$categoryId/recipes").build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "Запрос рецептов категории $categoryId завершился с HTTP ${response.code}")
                    return
                }

                val body = response.body?.string() ?: return
                apiJson.decodeFromString<List<Recipe>>(body)
            }
        } catch (e: IOException) {
            Log.e(TAG, "Ошибка запроса рецептов категории $categoryId", e)
        } catch (e: SerializationException) {
            Log.e(TAG, "Ошибка десериализации рецептов категории $categoryId", e)
        }
    }

    private fun navigateToSection(navController: NavController, destinationId: Int) {
        if (navController.currentDestination?.id == destinationId) return

        navController.navigate(destinationId, null, navOptions {
            popUpTo(R.id.categoriesListFragment)
            launchSingleTop = true
            if (destinationId == R.id.favoritesFragment) {
                anim {
                    popEnter = R.anim.slide_in_left
                    popExit = R.anim.slide_out_right
                }
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    private companion object {
        const val TAG = "MainActivity"
        const val CATEGORIES_URL = "https://recipes.aisprints.ru/api/category"
        const val REQUEST_TIMEOUT_MS = 10_000L
        val apiJson = Json { ignoreUnknownKeys = true }
    }
}
