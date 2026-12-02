package com.example.recipesapp.ui.recipes

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.fragment.app.replace
import com.example.recipesapp.R
import com.example.recipesapp.ui.recipes.recipe.RecipeFragment

internal fun Fragment.openRecipeByRecipeId(recipeId: Int) {
    val bundle = Bundle().apply {
        putInt(RecipeFragment.ARG_RECIPE_ID, recipeId)
    }

    parentFragmentManager.commit {
        setReorderingAllowed(true)
        replace<RecipeFragment>(R.id.mainContainer, args = bundle)
        addToBackStack(null)
    }
}
