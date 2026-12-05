package com.example.recipesapp.ui.recipes.recipe

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.recipesapp.data.RecipesRepository
import com.example.recipesapp.data.getFavorites
import com.example.recipesapp.data.recipeImageUrl
import com.example.recipesapp.data.saveFavorites
import com.example.recipesapp.model.Recipe
import com.example.recipesapp.ui.recipeRequestDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RecipeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RecipesRepository()
    private var loadJob: Job? = null
    private val _loadErrors = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val loadErrors = _loadErrors.asSharedFlow()

    private val _recipeState = MutableLiveData(RecipeState(isLoading = true))
    val recipeState: LiveData<RecipeState> = _recipeState

    fun loadRecipe(recipeId: Int): Job {
        loadJob?.cancel()
        return viewModelScope.launch {
            val application = getApplication<Application>()
            val recipe = withContext(recipeRequestDispatcher) {
                repository.getRecipeById(recipeId)
            }
            if (recipe == null) {
                _loadErrors.tryEmit(Unit)
            }
            val isFavorite = recipe != null && recipeId.toString() in application.getFavorites()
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
        val currentState = _recipeState.value ?: return
        val recipeId = currentState.recipe?.id?.toString() ?: return
        val application = getApplication<Application>()
        val favorites = application.getFavorites()
        val isFavorite = !favorites.remove(recipeId)
        if (isFavorite) {
            favorites.add(recipeId)
        }
        application.saveFavorites(favorites)
        _recipeState.value = currentState.copy(isFavorite = isFavorite)
    }

    data class RecipeState(
        val recipe: Recipe? = null,
        val isFavorite: Boolean = false,
        val portionsCount: Int = 1,
        val recipeImageUrl: String? = null,
        val isLoading: Boolean = false
    )
}
