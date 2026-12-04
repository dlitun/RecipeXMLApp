package com.example.recipesapp.ui

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.asCoroutineDispatcher
import java.util.concurrent.Executors

internal val recipeRequestDispatcher: CoroutineDispatcher =
    Executors.newFixedThreadPool(10).asCoroutineDispatcher()
