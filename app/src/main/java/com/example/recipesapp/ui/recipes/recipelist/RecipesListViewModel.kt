package com.example.recipesapp.ui.recipes.recipelist

import android.app.Application
import android.graphics.drawable.Drawable
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.recipesapp.data.STUB
import com.example.recipesapp.model.Recipe

class RecipesListViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableLiveData<RecipesListState>()
    val state: LiveData<RecipesListState> = _state

    fun loadRecipes(categoryId: Int?, categoryName: String?, categoryImageUrl: String?) {
        val recipes = categoryId?.let(STUB::getRecipesByCategoryId).orEmpty()
        val categoryImage = categoryImageUrl?.let(::loadCategoryImage)
        _state.value = RecipesListState(categoryName, categoryImage, recipes)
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
