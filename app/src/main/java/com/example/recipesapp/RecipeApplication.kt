package com.example.recipesapp

import android.app.Application
import com.example.recipesapp.di.AppContainer

class RecipeApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(applicationContext)
    }
}
