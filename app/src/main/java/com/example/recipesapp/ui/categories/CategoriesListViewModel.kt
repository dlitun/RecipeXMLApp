package com.example.recipesapp.ui.categories

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.recipesapp.data.RecipesRepository
import com.example.recipesapp.model.Category
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class CategoriesListViewModel(private val application: Application) : AndroidViewModel(application) {
    private val repository = RecipesRepository()
    private var loadJob: Job? = null
    private val _loadErrors = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val loadErrors = _loadErrors.asSharedFlow()

    private val _state = MutableLiveData<CategoriesListState>()
    val state: LiveData<CategoriesListState> = _state

    fun loadCategories(): Job {
        loadJob?.cancel()
        return viewModelScope.launch {
            val cachedCategories = repository.getCategoriesFromCache(application)
            if (cachedCategories.isNotEmpty()) {
                _state.value = CategoriesListState(cachedCategories)
            }

            val categories = repository.getCategories()
            if (categories == null) {
                if (_state.value?.categories.isNullOrEmpty()) {
                    _loadErrors.tryEmit(Unit)
                }
                return@launch
            }
            repository.saveCategoriesToCache(application, categories)
            _state.value = CategoriesListState(categories)
        }.also { loadJob = it }
    }

    data class CategoriesListState(val categories: List<Category>)
}
