package com.example.recipesapp.ui.recipes

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.fragment.app.replace
import com.example.recipesapp.R
import com.example.recipesapp.data.STUB
import com.example.recipesapp.ui.recipes.recipe.RecipeFragment

internal fun Fragment.openRecipeByRecipeId(recipeId: Int) {
    val recipe = STUB.getRecipeById(recipeId) ?: return
    val bundle = Bundle().apply {
        putParcelable(RecipeFragment.ARG_RECIPE, recipe)
    }

    parentFragmentManager.commit {
        setReorderingAllowed(true)
        replace<RecipeFragment>(R.id.mainContainer, args = bundle)
        addToBackStack(null)
    }
}
