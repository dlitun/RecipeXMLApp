package com.example.recipesapp.ui.categories

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.recipesapp.RecipeApplication
import com.example.recipesapp.databinding.FragmentListCategoriesBinding
import com.example.recipesapp.di.CategoriesListViewModelFactory
import com.example.recipesapp.model.Category
import com.example.recipesapp.ui.loadWhileResumed

class CategoriesListFragment : Fragment() {

    private val viewModel: CategoriesListViewModel by viewModels {
        val application = requireActivity().application as RecipeApplication
        CategoriesListViewModelFactory(application.appContainer)
    }

    private var _binding: FragmentListCategoriesBinding? = null
    private val binding get() = _binding ?: error("FragmentListCategoriesBinding is null")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListCategoriesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.state.observe(viewLifecycleOwner) { state ->
            renderCategories(state.categories)
        }
        loadWhileResumed(viewModel.loadErrors, viewModel::loadCategories)
    }

    private fun renderCategories(categories: List<Category>) {
        val categoriesAdapter = CategoriesListAdapter(categories)

        categoriesAdapter.setOnItemClickListener(object : CategoriesListAdapter.OnItemClickListener {
            override fun onItemClick(categoryId: Int) {
                openRecipesByCategoryId(categoryId)
            }
        })

        binding.rvCategories.adapter = categoriesAdapter
    }

    private fun openRecipesByCategoryId(categoryId: Int) {
        val category = viewModel.state.value?.categories?.find { it.id == categoryId }
            ?: throw IllegalArgumentException("Category with ID $categoryId not found")
        val direction = CategoriesListFragmentDirections.actionCategoriesListFragmentToRecipesListFragment(category)
        findNavController().navigate(direction)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
