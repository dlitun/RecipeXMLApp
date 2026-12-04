package com.example.recipesapp.ui.categories

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipesapp.data.RecipesRepository
import com.example.recipesapp.model.Category
import com.example.recipesapp.ui.recipeRequestDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CategoriesListViewModel : ViewModel() {
    private val repository = RecipesRepository()
    private var loadJob: Job? = null
    private val _loadErrors = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val loadErrors = _loadErrors.asSharedFlow()

    private val _state = MutableLiveData<CategoriesListState>()
    val state: LiveData<CategoriesListState> = _state

    fun loadCategories(): Job {
        loadJob?.cancel()
        return viewModelScope.launch {
            val categories = withContext(recipeRequestDispatcher) { repository.getCategories() }
            if (categories == null) {
                _loadErrors.tryEmit(Unit)
                return@launch
            }
            _state.value = CategoriesListState(categories)
        }.also { loadJob = it }
    }

    data class CategoriesListState(val categories: List<Category>)
}
