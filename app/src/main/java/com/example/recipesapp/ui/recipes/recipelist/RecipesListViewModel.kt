package com.example.recipesapp.ui.recipes.recipelist

import android.app.Application
import android.graphics.drawable.Drawable
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.recipesapp.R
import com.example.recipesapp.data.RecipesRepository
import com.example.recipesapp.model.Recipe
import com.example.recipesapp.ui.recipeRequestDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RecipesListViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RecipesRepository()
    private var loadJob: Job? = null

    private val _state = MutableLiveData<RecipesListState>()
    val state: LiveData<RecipesListState> = _state

    fun loadRecipes(categoryId: Int?, categoryName: String?, categoryImageUrl: String?) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val categoryImage = withContext(recipeRequestDispatcher) {
                categoryImageUrl?.let(::loadCategoryImage)
            }
            _state.value = RecipesListState(categoryName, categoryImage, emptyList())
            if (categoryId == null) return@launch

            val recipes = withContext(recipeRequestDispatcher) {
                repository.getRecipesByCategoryId(categoryId)
            }
            if (recipes == null) {
                val application = getApplication<Application>()
                Toast.makeText(application, R.string.data_load_error, Toast.LENGTH_SHORT).show()
                return@launch
            }
            _state.value = RecipesListState(categoryName, categoryImage, recipes)
        }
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
