package com.example.recipesapp.ui.recipes.recipelist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.recipesapp.R
import com.example.recipesapp.RecipeApplication
import com.example.recipesapp.databinding.FragmentRecipesListBinding
import com.example.recipesapp.di.RecipesListViewModelFactory
import com.example.recipesapp.ui.loadRecipeImage
import com.example.recipesapp.ui.loadWhileResumed

class RecipesListFragment : Fragment() {

    private val args: RecipesListFragmentArgs by navArgs()
    private val viewModel: RecipesListViewModel by viewModels {
        val application = requireActivity().application as RecipeApplication
        RecipesListViewModelFactory(application.appContainer)
    }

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
        val category = args.category
        loadWhileResumed(viewModel.loadErrors) {
            viewModel.loadRecipes(
                categoryId = category.id,
                categoryName = category.title,
                categoryImageFileName = category.imageUrl
            )
        }
    }

    private fun renderState(state: RecipesListViewModel.RecipesListState) {
        binding.tvHeaderTitle.text = state.categoryName ?: getString(R.string.title_recipes)
        Glide.with(this).loadRecipeImage(state.categoryImageUrl, binding.ivHeader)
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
        Glide.with(this).clear(binding.ivHeader)
        super.onDestroyView()
        _binding = null
    }
}
