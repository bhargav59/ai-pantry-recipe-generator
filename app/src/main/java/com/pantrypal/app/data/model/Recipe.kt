package com.pantrypal.app.data.model

import com.google.gson.annotations.SerializedName

/**
 * Represents a single recipe loaded from the embedded JSON database.
 * Contains all information needed to display and match recipes.
 */
data class Recipe(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("category") val category: String,
    @SerializedName("cuisine") val cuisine: String,
    @SerializedName("prepTime") val prepTime: Int,       // minutes
    @SerializedName("cookTime") val cookTime: Int,       // minutes
    @SerializedName("servings") val servings: Int,
    @SerializedName("difficulty") val difficulty: String, // Easy, Medium, Hard
    @SerializedName("ingredients") val ingredients: List<RecipeIngredient>,
    @SerializedName("instructions") val instructions: List<String>,
    @SerializedName("imageUrl") val imageUrl: String = "",
    @SerializedName("tags") val tags: List<String> = emptyList(),
    @SerializedName("isChefSpecial") val isChefSpecial: Boolean = false
) {
    /** Total time in minutes */
    val totalTime: Int get() = prepTime + cookTime

    /** List of just the ingredient names (lowercase, trimmed) for matching */
    val ingredientNames: List<String>
        get() = ingredients.map { it.name.lowercase().trim() }
}

/**
 * Individual ingredient within a recipe with quantity and unit.
 */
data class RecipeIngredient(
    @SerializedName("name") val name: String,
    @SerializedName("quantity") val quantity: String,
    @SerializedName("unit") val unit: String
)

/**
 * Result of matching a recipe against user's available ingredients.
 * Used to rank and display recipes on the results screen.
 */
data class RecipeMatch(
    val recipe: Recipe,
    val matchedIngredients: List<String>,
    val missingIngredients: List<String>,
    val matchScore: Float // 0.0 to 1.0 — used_ingredients / total_recipe_ingredients
) {
    /** Match percentage as an integer (0–100) */
    val matchPercentage: Int get() = (matchScore * 100).toInt()
}
