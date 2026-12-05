package com.example.recipesapp.ui.recipes.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.recipesapp.data.RecipesRepository
import com.example.recipesapp.model.Recipe
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: RecipesRepository
) : ViewModel() {
    private var refreshJob: Job? = null
    private val _loadErrors = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val loadErrors = _loadErrors.asSharedFlow()

    private val _state = MutableLiveData<FavoritesState>()
    val state: LiveData<FavoritesState> = _state

    fun refreshFavorites(): Job {
        refreshJob?.cancel()
        return viewModelScope.launch {
            val pendingIds = repository.importCachedFavorites()
            updateFavorites()
            if (pendingIds.isNotEmpty()) {
                val importedAll = repository.downloadLegacyFavorites(pendingIds)
                updateFavorites()
                if (!importedAll) {
                    _loadErrors.tryEmit(Unit)
                }
            }
        }.also { refreshJob = it }
    }

    private suspend fun updateFavorites() {
        val updatedState = FavoritesState(repository.getFavoriteRecipes())
        if (_state.value != updatedState) {
            _state.value = updatedState
        }
    }

    data class FavoritesState(val recipes: List<Recipe>)
}
