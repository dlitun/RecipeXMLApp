package com.example.recipesapp.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import com.example.recipesapp.R
import com.example.recipesapp.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private var _binding: ActivityMainBinding? = null
    private val binding
        get() = _binding ?: error("ActivityMainBinding is null")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
}
