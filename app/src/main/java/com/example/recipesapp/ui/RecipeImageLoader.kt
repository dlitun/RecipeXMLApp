package com.example.recipesapp.ui

import android.widget.ImageView
import com.bumptech.glide.RequestManager
import com.example.recipesapp.R

internal fun RequestManager.loadRecipeImage(url: String?, target: ImageView) {
    load(url)
        .placeholder(R.drawable.img_placeholder)
        .error(R.drawable.img_error)
        .into(target)
}
