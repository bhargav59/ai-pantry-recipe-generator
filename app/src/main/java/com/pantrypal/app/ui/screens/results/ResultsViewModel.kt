package com.pantrypal.app.ui.screens.results

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pantrypal.app.PantryPalApp
import com.pantrypal.app.data.model.RecipeMatch
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for the Results screen.
 * Handles recipe matching, Chef's Special unlock, and favourites.
 */
class ResultsViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PantryPalApp
    private val recipeRepo = app.recipeRepository
    val isProUser = app.billingManager.isProUser

    /** List of matched recipes, sorted by score */
    private val _matches = MutableStateFlow<List<RecipeMatch>>(emptyList())
    val matches: StateFlow<List<RecipeMatch>> = _matches.asStateFlow()

    /** Loading state during matching */
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /** Set of unlocked chef special recipe IDs (via rewarded ads) */
    private val _unlockedSpecials = MutableStateFlow<Set<Int>>(emptySet())
    val unlockedSpecials: StateFlow<Set<Int>> = _unlockedSpecials.asStateFlow()

    /** Favourite recipe IDs for showing heart icons */
    val favouriteIds: StateFlow<List<Int>> = recipeRepo.getAllFavouriteIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Finds recipes matching the given ingredient list.
     * This is the core feature triggered by "Find Recipes" button.
     */
    fun findMatches(ingredientNames: List<String>) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val results = recipeRepo.findMatches(ingredientNames)
                _matches.value = results
            } catch (e: Exception) {
                _matches.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Unlocks a chef's special recipe (after watching rewarded ad).
     */
    fun unlockChefSpecial(recipeId: Int) {
        _unlockedSpecials.value = _unlockedSpecials.value + recipeId
    }

    /**
     * Checks if a chef's special recipe is unlocked.
     */
    fun isSpecialUnlocked(recipeId: Int): Boolean {
        return isProUser.value || recipeId in _unlockedSpecials.value
    }

    fun toggleFavourite(match: RecipeMatch) {
        viewModelScope.launch {
            val isFav = match.recipe.id in favouriteIds.value
            if (isFav) {
                recipeRepo.removeFavourite(match.recipe.id)
            } else {
                recipeRepo.addFavourite(match.recipe)
            }
        }
    }
}
