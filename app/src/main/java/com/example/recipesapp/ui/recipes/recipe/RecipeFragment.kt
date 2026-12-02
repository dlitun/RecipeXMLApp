package com.example.recipesapp.ui.recipes.recipe

import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.RecyclerView
import com.example.recipesapp.R
import com.example.recipesapp.databinding.FragmentRecipeBinding
import com.example.recipesapp.model.Recipe
import com.google.android.material.divider.MaterialDividerItemDecoration

class RecipeFragment : Fragment() {

    companion object {
        const val ARG_RECIPE_ID = "ARG_RECIPE_ID"
    }

    private val viewModel: RecipeViewModel by viewModels()

    private var _binding: FragmentRecipeBinding? = null
    private val binding get() = _binding ?: error("FragmentRecipeBinding is null")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val args = arguments
        if (args != null && args.containsKey(ARG_RECIPE_ID)) {
            viewModel.loadRecipe(args.getInt(ARG_RECIPE_ID))
        }
    }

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
    }

    private fun initUI() {
        binding.btnToggleFavorite.setOnClickListener {
            viewModel.onFavoritesClicked()
        }

        var recipeInitialized = false
        viewModel.recipeState.observe(viewLifecycleOwner) { state ->
            val recipe = state.recipe
            setRecipeContentVisible(recipe != null)
            if (recipe == null) {
                binding.tvHeaderTitle.setText(R.string.recipe_unavailable)
                return@observe
            }

            binding.tvHeaderTitle.text = recipe.title
            if (!recipeInitialized) {
                loadRecipeImage(recipe)
                initRecycler(recipe)
                recipeInitialized = true
            }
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

    private fun loadRecipeImage(recipeData: Recipe) {
        try {
            requireContext().assets.open(recipeData.imageUrl).use { inputStream ->
                val drawable = Drawable.createFromStream(inputStream, recipeData.imageUrl)
                binding.ivHeader.setImageDrawable(drawable)
            }
        } catch (e: Exception) {
            Log.e("RecipeFragment", "Error loading recipe image: ${recipeData.imageUrl}", e)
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

    private fun initRecycler(recipeData: Recipe) {
        val ingredientsAdapter = IngredientsAdapter(recipeData.ingredients)
        binding.rvIngredients.adapter = ingredientsAdapter
        binding.rvMethod.adapter = MethodAdapter(recipeData.method)

        val portionsSeekBar = binding.sbPortions
        binding.tvPortionsCount.text = portionsSeekBar.progress.toString()
        if (portionsSeekBar.progress != 1) {
            ingredientsAdapter.updateIngredients(portionsSeekBar.progress)
        }
        portionsSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {
                binding.tvPortionsCount.text = progress.toString()
                ingredientsAdapter.updateIngredients(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })

        addDivider(binding.rvIngredients)
        addDivider(binding.rvMethod)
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
        super.onDestroyView()
        _binding = null
    }
}
