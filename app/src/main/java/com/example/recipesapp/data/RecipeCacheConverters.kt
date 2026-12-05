package com.example.recipesapp.data

import androidx.room3.ColumnTypeConverter
import com.example.recipesapp.model.Ingredient
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class RecipeCacheConverters {
    @ColumnTypeConverter
    fun ingredientsToJson(ingredients: List<Ingredient>): String = Json.encodeToString(ingredients)

    @ColumnTypeConverter
    fun ingredientsFromJson(json: String): List<Ingredient> = Json.decodeFromString(json)

    @ColumnTypeConverter
    fun methodToJson(method: List<String>): String = Json.encodeToString(method)

    @ColumnTypeConverter
    fun methodFromJson(json: String): List<String> = Json.decodeFromString(json)
}
