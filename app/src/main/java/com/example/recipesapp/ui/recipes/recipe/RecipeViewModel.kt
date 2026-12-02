package com.example.recipesapp.ui.recipes.recipe

import android.app.Application
import android.graphics.drawable.Drawable
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.recipesapp.data.STUB
import com.example.recipesapp.data.getFavorites
import com.example.recipesapp.data.saveFavorites
import com.example.recipesapp.model.Recipe

class RecipeViewModel(application: Application) : AndroidViewModel(application) {

    private val _recipeState = MutableLiveData(RecipeState())
    val recipeState: LiveData<RecipeState> = _recipeState

    fun loadRecipe(recipeId: Int) {
        // TODO: load from network
        val recipe = STUB.getRecipeById(recipeId)
        val application = getApplication<Application>()
        val isFavorite = recipe != null && recipeId.toString() in application.getFavorites()
        val portionsCount = _recipeState.value?.portionsCount ?: 1
        val recipeImage = recipe?.let { loadRecipeImage(application, it.imageUrl) }
        _recipeState.value = RecipeState(recipe, isFavorite, portionsCount, recipeImage)
    }

    private fun loadRecipeImage(application: Application, fileName: String): Drawable? {
        return try {
            val drawable = application.assets.open(fileName).use { inputStream ->
                Drawable.createFromStream(inputStream, fileName)
            }
            if (drawable == null) {
                Log.e("RecipeViewModel", "Error decoding recipe image: $fileName")
            }
            drawable
        } catch (e: Exception) {
            Log.e("RecipeViewModel", "Error loading recipe image: $fileName", e)
            null
        }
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
        val recipeImage: Drawable? = null
    )
}
