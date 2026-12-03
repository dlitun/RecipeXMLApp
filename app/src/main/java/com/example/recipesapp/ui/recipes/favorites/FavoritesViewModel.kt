package com.example.recipesapp.ui.recipes.favorites

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.recipesapp.data.STUB
import com.example.recipesapp.data.getFavorites
import com.example.recipesapp.model.Recipe

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableLiveData<FavoritesState>()
    val state: LiveData<FavoritesState> = _state

    fun refreshFavorites() {
        val recipeIds = getApplication<Application>().getFavorites().mapNotNull { it.toIntOrNull() }.toSet()
        val updatedState = FavoritesState(STUB.getRecipesByIds(recipeIds))
        if (_state.value != updatedState) {
            _state.value = updatedState
        }
    }

    data class FavoritesState(val recipes: List<Recipe>)
}
