package com.pantrypal.app.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.pantrypal.app.data.model.Recipe

/**
 * Loads the embedded recipe JSON database from assets.
 * The JSON file contains 500 recipes with ingredients, instructions, etc.
 * Recipes are cached in memory after first load for fast access.
 */
class RecipeJsonLoader(private val context: Context) {

    private var cachedRecipes: List<Recipe>? = null

    /**
     * Loads all recipes from the assets/recipes.json file.
     * Returns cached version on subsequent calls for performance.
     *
     * @return List of all recipes in the database
     */
    fun loadRecipes(): List<Recipe> {
        cachedRecipes?.let { return it }

        return try {
            val jsonString = context.assets
                .open("recipes.json")
                .bufferedReader()
                .use { it.readText() }

            val type = object : TypeToken<List<Recipe>>() {}.type
            val recipes: List<Recipe> = Gson().fromJson(jsonString, type)
            cachedRecipes = recipes
            recipes
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Finds a single recipe by its unique ID.
     *
     * @param id The recipe ID to look up
     * @return The recipe if found, null otherwise
     */
    fun getRecipeById(id: Int): Recipe? {
        return loadRecipes().find { it.id == id }
    }

    /**
     * Returns all unique categories across all recipes.
     */
    fun getCategories(): List<String> {
        return loadRecipes().map { it.category }.distinct().sorted()
    }

    /**
     * Clears the in-memory cache to free memory.
     */
    fun clearCache() {
        cachedRecipes = null
    }
}
