package com.example.recipesapp.ui.recipes.recipelist

import android.app.Application
import android.graphics.drawable.Drawable
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.recipesapp.data.RecipesRepository
import com.example.recipesapp.model.Recipe
import com.example.recipesapp.ui.recipeRequestDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RecipesListViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RecipesRepository()
    private var loadJob: Job? = null
    private val _loadErrors = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val loadErrors = _loadErrors.asSharedFlow()

    private val _state = MutableLiveData<RecipesListState>()
    val state: LiveData<RecipesListState> = _state

    fun loadRecipes(categoryId: Int?, categoryName: String?, categoryImageUrl: String?): Job {
        loadJob?.cancel()
        return viewModelScope.launch {
            val (recipes, categoryImage) = withContext(recipeRequestDispatcher) {
                val image = categoryImageUrl?.let(::loadCategoryImage)
                val recipes = if (categoryId == null) {
                    emptyList()
                } else {
                    repository.getRecipesByCategoryId(categoryId)
                }
                recipes to image
            }
            if (recipes == null) {
                _loadErrors.tryEmit(Unit)
            }
            _state.value = RecipesListState(categoryName, categoryImage, recipes.orEmpty())
        }.also { loadJob = it }
    }

    private fun loadCategoryImage(fileName: String): Drawable? {
        return try {
            val drawable = getApplication<Application>().assets.open(fileName).use { inputStream ->
                Drawable.createFromStream(inputStream, fileName)
            }
            if (drawable == null) {
                Log.e("RecipesListViewModel", "Error decoding category image: $fileName")
            }
            drawable
        } catch (e: Exception) {
            Log.e("RecipesListViewModel", "Error loading category image: $fileName", e)
            null
        }
    }

    data class RecipesListState(
        val categoryName: String?,
        val categoryImage: Drawable?,
        val recipes: List<Recipe>
    )
}
