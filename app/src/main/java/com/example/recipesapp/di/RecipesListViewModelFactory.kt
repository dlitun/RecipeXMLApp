package com.example.recipesapp.di

import com.example.recipesapp.ui.recipes.recipelist.RecipesListViewModel

class RecipesListViewModelFactory(private val appContainer: AppContainer) : Factory<RecipesListViewModel> {
    override fun create(): RecipesListViewModel = RecipesListViewModel(appContainer.recipesRepository)
}
