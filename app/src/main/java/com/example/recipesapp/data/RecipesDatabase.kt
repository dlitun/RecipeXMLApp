package com.example.recipesapp.data

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL
import com.example.recipesapp.model.Category

@Database(
    entities = [Category::class, CachedRecipe::class, SavedRecipe::class],
    version = 3,
    exportSchema = false
)
abstract class RecipesDatabase : RoomDatabase() {
    abstract fun categoriesDao(): CategoriesDao
    abstract fun recipesDao(): RecipesDao

    companion object {
        private val MIGRATION_1_2 = Migration(1, 2) { connection ->
            connection.execSQL(
                """
                CREATE TABLE cached_recipes (
                    categoryId INTEGER NOT NULL,
                    recipeId INTEGER NOT NULL,
                    position INTEGER NOT NULL,
                    title TEXT NOT NULL,
                    ingredients TEXT NOT NULL,
                    method TEXT NOT NULL,
                    imageUrl TEXT NOT NULL,
                    PRIMARY KEY (categoryId, recipeId)
                )
                """.trimIndent()
            )
        }

        private val MIGRATION_2_3 = Migration(2, 3) { connection ->
            connection.execSQL(
                """
                CREATE TABLE saved_recipes (
                    recipeId INTEGER NOT NULL PRIMARY KEY,
                    title TEXT NOT NULL,
                    ingredients TEXT NOT NULL,
                    method TEXT NOT NULL,
                    imageUrl TEXT NOT NULL,
                    isFavorite INTEGER NOT NULL
                )
                """.trimIndent()
            )
        }

        @Volatile
        private var instance: RecipesDatabase? = null

        fun getInstance(context: Context): RecipesDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder<RecipesDatabase>(
                    context.applicationContext,
                    "recipes.db"
                )
                    .setDriver(AndroidSQLiteDriver())
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
    }
}
