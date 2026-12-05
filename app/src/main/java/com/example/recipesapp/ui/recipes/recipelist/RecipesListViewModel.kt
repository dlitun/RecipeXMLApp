package com.example.recipesapp.ui.recipes.recipelist

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipesapp.data.RecipesRepository
import com.example.recipesapp.data.recipeImageUrl
import com.example.recipesapp.model.Recipe
import com.example.recipesapp.ui.recipeRequestDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RecipesListViewModel : ViewModel() {
    private val repository = RecipesRepository()
    private var loadJob: Job? = null
    private val _loadErrors = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val loadErrors = _loadErrors.asSharedFlow()

    private val _state = MutableLiveData<RecipesListState>()
    val state: LiveData<RecipesListState> = _state

    fun loadRecipes(categoryId: Int?, categoryName: String?, categoryImageFileName: String?): Job {
        loadJob?.cancel()
        return viewModelScope.launch {
            val recipes = withContext(recipeRequestDispatcher) {
                if (categoryId == null) {
                    emptyList()
                } else {
                    repository.getRecipesByCategoryId(categoryId)
                }
            }
            if (recipes == null) {
                _loadErrors.tryEmit(Unit)
            }
            _state.value = RecipesListState(
                categoryName = categoryName,
                categoryImageUrl = recipeImageUrl(categoryImageFileName),
                recipes = recipes.orEmpty()
            )
        }.also { loadJob = it }
    }

    data class RecipesListState(
        val categoryName: String?,
        val categoryImageUrl: String?,
        val recipes: List<Recipe>
    )
}
