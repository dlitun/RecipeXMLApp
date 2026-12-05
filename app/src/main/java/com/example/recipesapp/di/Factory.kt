package com.example.recipesapp.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

interface Factory<T : ViewModel> : ViewModelProvider.Factory {
    fun create(): T

    override fun <VM : ViewModel> create(modelClass: Class<VM>): VM =
        checkNotNull(modelClass.cast(create()))
}
