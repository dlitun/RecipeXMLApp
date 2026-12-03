package com.example.recipesapp.ui.categories

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.recipesapp.data.STUB
import com.example.recipesapp.model.Category

class CategoriesListViewModel : ViewModel() {

    private val _state = MutableLiveData<CategoriesListState>()
    val state: LiveData<CategoriesListState> = _state

    fun loadCategories() {
        _state.value = CategoriesListState(STUB.getCategories())
    }

    data class CategoriesListState(val categories: List<Category>)
}
