package com.example.recipesapp.ui.recipes

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.recipesapp.R
import com.example.recipesapp.ui.recipes.recipe.RecipeFragment

internal fun Fragment.openRecipeByRecipeId(recipeId: Int) {
    val bundle = Bundle().apply {
        putInt(RecipeFragment.ARG_RECIPE_ID, recipeId)
    }

    findNavController().navigate(R.id.recipeFragment, bundle)
}
