package com.example.recipesapp.data

import android.net.Uri

private const val IMAGE_BASE_URL = "https://recipes.aisprints.ru/api/images/"

internal fun recipeImageUrl(fileName: String?): String? =
    fileName?.takeIf { it.isNotBlank() }?.let { IMAGE_BASE_URL + Uri.encode(it) }
