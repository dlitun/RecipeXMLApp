package com.example.recipesapp.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.recipesapp.data.RecipesRepository
import com.example.recipesapp.model.Category
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CategoriesListViewModel @Inject constructor(
    private val repository: RecipesRepository
) : ViewModel() {
    private var loadJob: Job? = null
    private val _loadErrors = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val loadErrors = _loadErrors.asSharedFlow()

    private val _state = MutableLiveData<CategoriesListState>()
    val state: LiveData<CategoriesListState> = _state

    fun loadCategories(): Job {
        loadJob?.cancel()
        return viewModelScope.launch {
            val cachedCategories = repository.getCategoriesFromCache()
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
            repository.saveCategoriesToCache(categories)
            _state.value = CategoriesListState(categories)
        }.also { loadJob = it }
    }

    data class CategoriesListState(val categories: List<Category>)
}
