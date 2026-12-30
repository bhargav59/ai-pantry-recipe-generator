package com.pantrypal.app.data.repository

import com.pantrypal.app.data.local.RecipeJsonLoader
import com.pantrypal.app.data.local.dao.FavouriteDao
import com.pantrypal.app.data.local.entity.FavouriteEntity
import com.pantrypal.app.data.model.Recipe
import com.pantrypal.app.data.model.RecipeMatch
import com.pantrypal.app.domain.RecipeMatcherEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Repository that orchestrates recipe data access and matching.
 * Acts as the single source of truth for recipe-related operations.
 */
class RecipeRepository(
    private val recipeLoader: RecipeJsonLoader,
    private val favouriteDao: FavouriteDao,
    private val matcherEngine: RecipeMatcherEngine
) {

    /**
     * Finds recipe matches for the given user ingredients.
     * Runs on IO dispatcher for performance.
     *
     * @param userIngredients List of ingredient names the user has
     * @return Sorted list of recipe matches
     */
    suspend fun findMatches(userIngredients: List<String>): List<RecipeMatch> {
        return withContext(Dispatchers.Default) {
            val recipes = recipeLoader.loadRecipes()
            matcherEngine.findMatches(userIngredients, recipes)
        }
    }

    /**
     * Gets a recipe by its ID.
     */
    suspend fun getRecipeById(id: Int): Recipe? {
        return withContext(Dispatchers.IO) {
            recipeLoader.getRecipeById(id)
        }
    }

    /**
     * Returns all recipes in the database.
     */
    suspend fun getAllRecipes(): List<Recipe> {
        return withContext(Dispatchers.IO) {
            recipeLoader.loadRecipes()
        }
    }

    // ---- Favourites ----

    fun getAllFavourites(): Flow<List<FavouriteEntity>> = favouriteDao.getAllFavourites()

    fun getAllFavouriteIds(): Flow<List<Int>> = favouriteDao.getAllFavouriteIds()

    fun isFavourite(recipeId: Int): Flow<Boolean> = favouriteDao.isFavourite(recipeId)

    suspend fun addFavourite(recipe: Recipe) {
        favouriteDao.insert(
            FavouriteEntity(
                recipeId = recipe.id,
                recipeName = recipe.name,
                category = recipe.category
            )
        )
    }

    suspend fun removeFavourite(recipeId: Int) {
        favouriteDao.deleteByRecipeId(recipeId)
    }
}
