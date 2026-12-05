package com.example.recipesapp.di

import com.example.recipesapp.ui.recipes.recipe.RecipeViewModel

class RecipeViewModelFactory(private val appContainer: AppContainer) : Factory<RecipeViewModel> {
    override fun create(): RecipeViewModel = RecipeViewModel(appContainer.recipesRepository)
}
