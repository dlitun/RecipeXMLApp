package com.example.recipesapp.data

import android.content.Context

private const val PREFERENCES_NAME = "recipe_preferences"
private const val FAVORITES_KEY = "favorite_recipe_ids"

private val Context.favoritePreferences
    get() = getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

private val preferencesLock = Any()

internal fun Context.getLegacyFavoriteIds(): Set<Int> = synchronized(preferencesLock) {
    favoritePreferences.getStringSet(FAVORITES_KEY, null).orEmpty()
        .mapNotNull { it.toIntOrNull() }
        .toSet()
}

internal fun Context.removeLegacyFavoriteIds(recipeIds: Set<Int>) = synchronized(preferencesLock) {
    val preferences = favoritePreferences
    val storedIds = preferences.getStringSet(FAVORITES_KEY, null).orEmpty()
    val remaining = storedIds.filterNot { it.toIntOrNull() in recipeIds }.toSet()
    if (remaining != storedIds) {
        preferences.edit().putStringSet(FAVORITES_KEY, remaining).apply()
    }
}
