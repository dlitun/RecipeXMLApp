package com.example.recipesapp.ui.recipes.favorites

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.recipesapp.R
import com.example.recipesapp.data.RecipesRepository
import com.example.recipesapp.data.getFavorites
import com.example.recipesapp.model.Recipe
import com.example.recipesapp.ui.recipeRequestDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RecipesRepository()
    private var refreshJob: Job? = null

    private val _state = MutableLiveData<FavoritesState>()
    val state: LiveData<FavoritesState> = _state

    fun refreshFavorites() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            val application = getApplication<Application>()
            val recipes = withContext(recipeRequestDispatcher) {
                val recipeIds = application.getFavorites().mapNotNull { it.toIntOrNull() }.toSet()
                repository.getRecipesByIds(recipeIds)
            }
            if (recipes == null) {
                Toast.makeText(application, R.string.data_load_error, Toast.LENGTH_SHORT).show()
                return@launch
            }
            val updatedState = FavoritesState(recipes)
            if (_state.value != updatedState) {
                _state.value = updatedState
            }
        }
    }

    data class FavoritesState(val recipes: List<Recipe>)
}
