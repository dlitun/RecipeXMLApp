package com.example.recipesapp.ui.recipes.recipe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.recipesapp.data.RecipesRepository
import com.example.recipesapp.data.recipeImageUrl
import com.example.recipesapp.model.Recipe
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class RecipeViewModel @Inject constructor(
    private val repository: RecipesRepository
) : ViewModel() {
    private var loadJob: Job? = null
    private val _loadErrors = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val loadErrors = _loadErrors.asSharedFlow()

    private val _recipeState = MutableLiveData(RecipeState(isLoading = true))
    val recipeState: LiveData<RecipeState> = _recipeState

    fun loadRecipe(recipeId: Int): Job {
        loadJob?.cancel()
        return viewModelScope.launch {
            val recipe = repository.getRecipeById(recipeId)
            if (recipe == null) {
                _loadErrors.tryEmit(Unit)
            }
            val isFavorite = recipe != null && repository.isFavorite(recipeId)
            val portionsCount = _recipeState.value?.portionsCount ?: 1
            _recipeState.value = RecipeState(
                recipe = recipe,
                isFavorite = isFavorite,
                portionsCount = portionsCount,
                recipeImageUrl = recipeImageUrl(recipe?.imageUrl)
            )
        }.also { loadJob = it }
    }

    fun onPortionsChanged(portionsCount: Int) {
        val currentState = _recipeState.value ?: return
        if (portionsCount !in 1..5 || portionsCount == currentState.portionsCount) return

        _recipeState.value = currentState.copy(portionsCount = portionsCount)
    }

    fun onFavoritesClicked() {
        val recipe = _recipeState.value?.recipe ?: return
        viewModelScope.launch {
            val isFavorite = repository.toggleFavorite(recipe)
            val state = _recipeState.value ?: return@launch
            if (state.recipe?.id == recipe.id) {
                _recipeState.value = state.copy(isFavorite = isFavorite)
            }
        }
    }

    data class RecipeState(
        val recipe: Recipe? = null,
        val isFavorite: Boolean = false,
        val portionsCount: Int = 1,
        val recipeImageUrl: String? = null,
        val isLoading: Boolean = false
    )
}
