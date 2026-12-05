package com.example.recipesapp.ui.recipes.favorites

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.recipesapp.data.RecipesRepository
import com.example.recipesapp.model.Recipe
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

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
            val pendingIds = repository.importCachedFavorites(application)
            updateFavorites(application)
            if (pendingIds.isNotEmpty()) {
                val importedAll = repository.downloadLegacyFavorites(application, pendingIds)
                updateFavorites(application)
                if (!importedAll && _state.value?.recipes.isNullOrEmpty()) {
                    _loadErrors.tryEmit(Unit)
                }
            }
        }.also { refreshJob = it }
    }

    private suspend fun updateFavorites(application: Application) {
        val updatedState = FavoritesState(repository.getFavoriteRecipes(application))
        if (_state.value != updatedState) {
            _state.value = updatedState
        }
    }

    data class FavoritesState(val recipes: List<Recipe>)
}
