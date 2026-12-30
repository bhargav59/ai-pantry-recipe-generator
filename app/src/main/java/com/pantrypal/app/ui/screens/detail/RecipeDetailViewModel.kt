package com.pantrypal.app.ui.screens.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pantrypal.app.PantryPalApp
import com.pantrypal.app.data.model.Recipe
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for the Recipe Detail screen.
 * Loads full recipe details and manages favourite state.
 */
class RecipeDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PantryPalApp
    private val recipeRepo = app.recipeRepository
    val isProUser = app.billingManager.isProUser

    private val _recipe = MutableStateFlow<Recipe?>(null)
    val recipe: StateFlow<Recipe?> = _recipe.asStateFlow()

    private val _isFavourite = MutableStateFlow(false)
    val isFavourite: StateFlow<Boolean> = _isFavourite.asStateFlow()

    private val _userIngredients = MutableStateFlow<List<String>>(emptyList())
    val userIngredients: StateFlow<List<String>> = _userIngredients.asStateFlow()

    /**
     * Loads a recipe by ID and observes its favourite state.
     */
    fun loadRecipe(recipeId: Int, userIngredientNames: List<String> = emptyList()) {
        _userIngredients.value = userIngredientNames.map { it.lowercase().trim() }

        viewModelScope.launch {
            val recipe = recipeRepo.getRecipeById(recipeId)
            _recipe.value = recipe

            if (recipe != null) {
                recipeRepo.isFavourite(recipe.id).collect { fav ->
                    _isFavourite.value = fav
                }
            }
        }
    }

    fun toggleFavourite() {
        val recipe = _recipe.value ?: return
        viewModelScope.launch {
            if (_isFavourite.value) {
                recipeRepo.removeFavourite(recipe.id)
            } else {
                recipeRepo.addFavourite(recipe)
            }
        }
    }

    /**
     * Returns the list of missing ingredients (recipe ingredients not in user's pantry).
     * Used for the shopping list export (Pro feature).
     */
    fun getMissingIngredients(): List<String> {
        val recipe = _recipe.value ?: return emptyList()
        val userIngs = _userIngredients.value.map { it.lowercase() }.toSet()

        return recipe.ingredients
            .filter { recipeIng ->
                val normalized = recipeIng.name.lowercase().trim()
                !userIngs.any { it.contains(normalized) || normalized.contains(it) }
            }
            .map { "${it.quantity} ${it.unit} ${it.name}".trim() }
    }
}
