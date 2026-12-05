package com.example.recipesapp.ui.recipes.recipelist

import android.app.Application
import androidx.lifecycle.AndroidViewModel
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

class RecipesListViewModel(private val application: Application) : AndroidViewModel(application) {
    private val repository = RecipesRepository()
    private var loadJob: Job? = null
    private val _loadErrors = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val loadErrors = _loadErrors.asSharedFlow()

    private val _state = MutableLiveData<RecipesListState>()
    val state: LiveData<RecipesListState> = _state

    fun loadRecipes(categoryId: Int?, categoryName: String?, categoryImageFileName: String?): Job {
        loadJob?.cancel()
        return viewModelScope.launch {
            val cachedRecipes = categoryId?.let {
                repository.getRecipesFromCache(application, it)
            }.orEmpty()
            val cachedState = RecipesListState(
                categoryName = categoryName,
                categoryImageUrl = recipeImageUrl(categoryImageFileName),
                recipes = cachedRecipes
            )
            _state.value = cachedState
            if (categoryId == null) return@launch

            val recipes = repository.getRecipesByCategoryId(categoryId)
            if (recipes == null) {
                if (cachedRecipes.isEmpty()) _loadErrors.tryEmit(Unit)
                return@launch
            }

            repository.saveRecipesToCache(application, categoryId, recipes)
            _state.value = cachedState.copy(recipes = recipes)
        }.also { loadJob = it }
    }

    data class RecipesListState(
        val categoryName: String?,
        val categoryImageUrl: String?,
        val recipes: List<Recipe>
    )
}
