package com.example.recipesapp.ui.recipes.recipe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.recipesapp.R
import com.example.recipesapp.RecipeApplication
import com.example.recipesapp.databinding.FragmentRecipeBinding
import com.example.recipesapp.di.RecipeViewModelFactory
import com.example.recipesapp.ui.loadRecipeImage
import com.example.recipesapp.ui.loadWhileResumed
import com.google.android.material.divider.MaterialDividerItemDecoration

class RecipeFragment : Fragment() {

    private val args: RecipeFragmentArgs by navArgs()
    private val viewModel: RecipeViewModel by viewModels {
        val application = requireActivity().application as RecipeApplication
        RecipeViewModelFactory(application.appContainer)
    }

    private var _binding: FragmentRecipeBinding? = null
    private val binding get() = _binding ?: error("FragmentRecipeBinding is null")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initUI()
        loadWhileResumed(viewModel.loadErrors) { viewModel.loadRecipe(args.recipeId) }
    }

    private fun initUI() {
        binding.btnToggleFavorite.setOnClickListener {
            viewModel.onFavoritesClicked()
        }

        val portionsSeekBar = binding.sbPortions
        portionsSeekBar.setOnSeekBarChangeListener(
            PortionSeekBarListener { progress -> viewModel.onPortionsChanged(progress) }
        )

        val ingredientsAdapter = IngredientsAdapter()
        val methodAdapter = MethodAdapter()
        binding.rvIngredients.adapter = ingredientsAdapter
        binding.rvMethod.adapter = methodAdapter
        addDivider(binding.rvIngredients)
        addDivider(binding.rvMethod)

        viewModel.recipeState.observe(viewLifecycleOwner) { state ->
            val recipe = state.recipe
            setRecipeContentVisible(recipe != null)
            ingredientsAdapter.dataSet = recipe?.ingredients.orEmpty()
            methodAdapter.dataSet = recipe?.method.orEmpty()
            binding.tvHeaderTitle.isVisible = !state.isLoading
            if (recipe == null) {
                Glide.with(this).clear(binding.ivHeader)
                binding.tvHeaderTitle.setText(R.string.recipe_unavailable)
                return@observe
            }

            binding.tvHeaderTitle.text = recipe.title
            Glide.with(this).loadRecipeImage(state.recipeImageUrl, binding.ivHeader)
            binding.tvPortionsCount.text = state.portionsCount.toString()
            portionsSeekBar.progress = state.portionsCount
            ingredientsAdapter.updateIngredients(state.portionsCount)
            updateFavoriteButton(state.isFavorite)
        }
    }

    private fun setRecipeContentVisible(visible: Boolean) {
        with(binding) {
            ivHeader.isVisible = visible
            btnToggleFavorite.isVisible = visible
            tvIngredientsTitle.isVisible = visible
            portionsRow.isVisible = visible
            sbPortions.isVisible = visible
            rvIngredients.isVisible = visible
            tvMethodTitle.isVisible = visible
            rvMethod.isVisible = visible
        }
    }

    private fun updateFavoriteButton(isFavorite: Boolean) {
        val favoriteButton = binding.btnToggleFavorite
        if (isFavorite) {
            favoriteButton.setImageResource(R.drawable.ic_heart)
            favoriteButton.contentDescription = getString(R.string.remove_from_favorites)
        } else {
            favoriteButton.setImageResource(R.drawable.ic_heart_empty)
            favoriteButton.contentDescription = getString(R.string.add_to_favorites)
        }
    }

    private fun addDivider(recyclerView: RecyclerView) {
        val divider = MaterialDividerItemDecoration(
            requireContext(),
            MaterialDividerItemDecoration.VERTICAL
        ).apply {
            dividerColor = ContextCompat.getColor(requireContext(), R.color.divider_color)
            dividerThickness = resources.getDimensionPixelSize(R.dimen.spacing_1)
            dividerInsetStart = resources.getDimensionPixelSize(R.dimen.spacing_12)
            dividerInsetEnd = resources.getDimensionPixelSize(R.dimen.spacing_12)
            isLastItemDecorated = false
        }

        recyclerView.addItemDecoration(divider)
    }

    override fun onDestroyView() {
        Glide.with(this).clear(binding.ivHeader)
        super.onDestroyView()
        _binding = null
    }
}

private class PortionSeekBarListener(
    private val onChangeIngredients: (Int) -> Unit
) : SeekBar.OnSeekBarChangeListener {

    override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
        if (fromUser) {
            onChangeIngredients(progress)
        }
    }

    override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

    override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
}
