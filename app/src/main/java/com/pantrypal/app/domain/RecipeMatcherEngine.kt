package com.pantrypal.app.domain

import com.pantrypal.app.data.model.Recipe
import com.pantrypal.app.data.model.RecipeMatch

/**
 * Core recipe matching engine.
 * Implements the scoring algorithm: score = used_ingredients / total_recipe_ingredients
 *
 * Designed to run in < 200ms even with 500+ recipes.
 * Uses optimized string matching with pre-processed ingredient sets.
 */
class RecipeMatcherEngine {

    /**
     * Matches user ingredients against all recipes and returns ranked results.
     *
     * Algorithm:
     * 1. Normalize all user ingredients to lowercase
     * 2. For each recipe, check which of its ingredients the user has
     * 3. Calculate score = matched_count / total_recipe_ingredients
     * 4. Filter out recipes with 0 matches
     * 5. Sort by score descending (best matches first)
     *
     * @param userIngredients List of ingredient names the user has
     * @param recipes All available recipes to match against
     * @param minMatchScore Minimum score threshold (default 0.0 = show all with at least 1 match)
     * @return Sorted list of RecipeMatch results, highest score first
     */
    fun findMatches(
        userIngredients: List<String>,
        recipes: List<Recipe>,
        minMatchScore: Float = 0.0f
    ): List<RecipeMatch> {
        if (userIngredients.isEmpty() || recipes.isEmpty()) return emptyList()

        // Pre-process user ingredients into a set for O(1) lookups
        val userIngredientSet = userIngredients
            .map { normalizeIngredient(it) }
            .toSet()

        return recipes.mapNotNull { recipe ->
            val recipeIngredientNames = recipe.ingredientNames

            // Partition recipe ingredients into matched and missing
            val matched = mutableListOf<String>()
            val missing = mutableListOf<String>()

            for (ingredientName in recipeIngredientNames) {
                val normalized = normalizeIngredient(ingredientName)
                if (userIngredientSet.any { userIng ->
                        normalized.contains(userIng) || userIng.contains(normalized)
                    }) {
                    matched.add(ingredientName)
                } else {
                    missing.add(ingredientName)
                }
            }

            // Skip recipes with no matches
            if (matched.isEmpty()) return@mapNotNull null

            val score = matched.size.toFloat() / recipeIngredientNames.size.toFloat()

            // Apply minimum score threshold
            if (score < minMatchScore) return@mapNotNull null

            RecipeMatch(
                recipe = recipe,
                matchedIngredients = matched,
                missingIngredients = missing,
                matchScore = score
            )
        }.sortedByDescending { it.matchScore }
    }

    /**
     * Normalizes an ingredient name for consistent matching.
     * Removes common modifiers, plurals, and standardizes format.
     */
    private fun normalizeIngredient(name: String): String {
        return name.lowercase()
            .trim()
            .replace(Regex("\\s+"), " ")
            // Remove common quantity-related words
            .replace(Regex("^(fresh|dried|ground|chopped|sliced|diced|minced|whole|large|small|medium)\\s+"), "")
            // Remove trailing 's' for basic plural handling
            .removeSuffix("es")
            .removeSuffix("s")
            .trim()
    }
}
