package com.example.recipesapp.ui.categories

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.fragment.app.replace
import androidx.fragment.app.viewModels
import com.example.recipesapp.R
import com.example.recipesapp.databinding.FragmentListCategoriesBinding
import com.example.recipesapp.model.Category
import com.example.recipesapp.ui.recipes.recipelist.RecipesListFragment

class CategoriesListFragment : Fragment() {

    private val viewModel: CategoriesListViewModel by viewModels()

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
        viewModel.loadCategories()
    }

    private fun renderCategories(categories: List<Category>) {
        val categoriesAdapter = CategoriesListAdapter(categories)

        categoriesAdapter.setOnItemClickListener(object : CategoriesListAdapter.OnItemClickListener {
            override fun onItemClick(categoryId: Int) {
                categories.find { it.id == categoryId }?.let(::openRecipesByCategory)
            }
        })

        binding.rvCategories.adapter = categoriesAdapter
    }

    private fun openRecipesByCategory(category: Category) {
        val bundle = Bundle().apply {
            putInt(RecipesListFragment.ARG_CATEGORY_ID, category.id)
            putString(RecipesListFragment.ARG_CATEGORY_NAME, category.title)
            putString(RecipesListFragment.ARG_CATEGORY_IMAGE_URL, category.imageUrl)
        }

        parentFragmentManager.commit {
            setReorderingAllowed(true)
            replace<RecipesListFragment>(R.id.mainContainer, args = bundle)
            addToBackStack(null)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
