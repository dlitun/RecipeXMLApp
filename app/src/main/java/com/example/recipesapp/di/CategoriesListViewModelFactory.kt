package com.example.recipesapp.di

import com.example.recipesapp.ui.categories.CategoriesListViewModel

class CategoriesListViewModelFactory(private val appContainer: AppContainer) : Factory<CategoriesListViewModel> {
    override fun create(): CategoriesListViewModel = CategoriesListViewModel(appContainer.recipesRepository)
}
