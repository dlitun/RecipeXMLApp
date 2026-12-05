package com.example.recipesapp.di

import com.example.recipesapp.ui.recipes.favorites.FavoritesViewModel

class FavoritesViewModelFactory(private val appContainer: AppContainer) : Factory<FavoritesViewModel> {
    override fun create(): FavoritesViewModel = FavoritesViewModel(appContainer.recipesRepository)
}
