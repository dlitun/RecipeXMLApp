package com.example.recipesapp.ui.recipes.favorites

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.recipesapp.RecipeApplication
import com.example.recipesapp.databinding.FragmentFavoritesBinding
import com.example.recipesapp.di.FavoritesViewModelFactory
import com.example.recipesapp.ui.loadWhileResumed
import com.example.recipesapp.ui.recipes.recipelist.RecipesListAdapter

class FavoritesFragment : Fragment() {

    private val viewModel: FavoritesViewModel by viewModels {
        val application = requireActivity().application as RecipeApplication
        FavoritesViewModelFactory(application.appContainer)
    }

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding ?: error("FragmentFavoritesBinding is null")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.state.observe(viewLifecycleOwner, ::renderState)
        loadWhileResumed(viewModel.loadErrors, viewModel::refreshFavorites)
    }

    private fun renderState(state: FavoritesViewModel.FavoritesState) {
        val adapter = RecipesListAdapter(state.recipes)

        adapter.setOnItemClickListener(object : RecipesListAdapter.OnItemClickListener {
            override fun onItemClick(recipeId: Int) {
                val direction = FavoritesFragmentDirections.actionFavoritesFragmentToRecipeFragment(recipeId)
                findNavController().navigate(direction)
            }
        })

        binding.rvFavorites.adapter = adapter
        binding.rvFavorites.isVisible = state.recipes.isNotEmpty()
        binding.tvFavoritesEmpty.isVisible = state.recipes.isEmpty()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
