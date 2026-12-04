package com.example.recipesapp.ui.categories

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.recipesapp.R
import com.example.recipesapp.data.RecipesRepository
import com.example.recipesapp.model.Category
import com.example.recipesapp.ui.recipeRequestDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CategoriesListViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RecipesRepository()
    private var loadJob: Job? = null

    private val _state = MutableLiveData<CategoriesListState>()
    val state: LiveData<CategoriesListState> = _state

    fun loadCategories() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val categories = withContext(recipeRequestDispatcher) { repository.getCategories() }
            if (categories == null) {
                val application = getApplication<Application>()
                Toast.makeText(application, R.string.data_load_error, Toast.LENGTH_SHORT).show()
                return@launch
            }
            _state.value = CategoriesListState(categories)
        }
    }

    data class CategoriesListState(val categories: List<Category>)
}
