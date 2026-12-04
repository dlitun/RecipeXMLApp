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
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding
        get() = _binding ?: error("ActivityMainBinding is null")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "Метод onCreate() выполняется на потоке: ${Thread.currentThread().name}")
        Thread({
            Log.d(TAG, "Выполняю запрос на потоке: ${Thread.currentThread().name}")
            requestCategories()
        }, "category-request").start()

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

    private fun requestCategories() {
        try {
            val connection = URL(CATEGORIES_URL).openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "GET"
                connection.connectTimeout = REQUEST_TIMEOUT_MS
                connection.readTimeout = REQUEST_TIMEOUT_MS

                val status = connection.responseCode
                if (status !in 200..299) {
                    Log.e(TAG, "Запрос категорий завершился с HTTP $status")
                    return
                }

                val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                Log.d(TAG, "Исходный JSON: $body")

                categoryJson.decodeFromString<List<Category>>(body)
            } finally {
                connection.disconnect()
            }
        } catch (e: IOException) {
            Log.e(TAG, "Ошибка запроса категорий", e)
        } catch (e: SerializationException) {
            Log.e(TAG, "Ошибка десериализации категорий", e)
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
        const val REQUEST_TIMEOUT_MS = 10_000
        val categoryJson = Json { ignoreUnknownKeys = true }
    }
}
