package com.example.recipesapp.ui.recipes.favorites

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.recipesapp.data.RecipesRepository
import com.example.recipesapp.data.getFavorites
import com.example.recipesapp.model.Recipe
import com.example.recipesapp.ui.recipeRequestDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RecipesRepository()
    private var refreshJob: Job? = null
    private val _loadErrors = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val loadErrors = _loadErrors.asSharedFlow()

    private val _state = MutableLiveData<FavoritesState>()
    val state: LiveData<FavoritesState> = _state

    fun refreshFavorites(): Job {
        refreshJob?.cancel()
        return viewModelScope.launch {
            val application = getApplication<Application>()
            val recipes = withContext(recipeRequestDispatcher) {
                val recipeIds = application.getFavorites().mapNotNull { it.toIntOrNull() }.toSet()
                repository.getRecipesByIds(recipeIds)
            }
            if (recipes == null) {
                _loadErrors.tryEmit(Unit)
                return@launch
            }
            val updatedState = FavoritesState(recipes)
            if (_state.value != updatedState) {
                _state.value = updatedState
            }
        }.also { refreshJob = it }
    }

    data class FavoritesState(val recipes: List<Recipe>)
}
