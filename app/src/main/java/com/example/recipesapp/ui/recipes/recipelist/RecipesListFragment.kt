package com.example.recipesapp.ui.recipes.recipelist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.recipesapp.R
import com.example.recipesapp.databinding.FragmentRecipesListBinding

class RecipesListFragment : Fragment() {

    companion object {
        const val ARG_CATEGORY_ID = "ARG_CATEGORY_ID"
        const val ARG_CATEGORY_NAME = "ARG_CATEGORY_NAME"
        const val ARG_CATEGORY_IMAGE_URL = "ARG_CATEGORY_IMAGE_URL"
    }

    private val viewModel: RecipesListViewModel by viewModels()

    private var _binding: FragmentRecipesListBinding? = null
    private val binding get() = _binding ?: error("FragmentRecipesListBinding is null")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipesListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.state.observe(viewLifecycleOwner, ::renderState)
        val args = arguments
        viewModel.loadRecipes(
            categoryId = args?.takeIf { it.containsKey(ARG_CATEGORY_ID) }?.getInt(ARG_CATEGORY_ID),
            categoryName = args?.getString(ARG_CATEGORY_NAME),
            categoryImageUrl = args?.getString(ARG_CATEGORY_IMAGE_URL)
        )
    }

    private fun renderState(state: RecipesListViewModel.RecipesListState) {
        binding.tvHeaderTitle.text = state.categoryName ?: getString(R.string.title_recipes)
        binding.ivHeader.setImageDrawable(state.categoryImage)
        val adapter = RecipesListAdapter(state.recipes)

        adapter.setOnItemClickListener(object : RecipesListAdapter.OnItemClickListener {
            override fun onItemClick(recipeId: Int) {
                val direction = RecipesListFragmentDirections.actionRecipesListFragmentToRecipeFragment(recipeId)
                findNavController().navigate(direction)
            }
        })

        binding.rvRecipes.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
