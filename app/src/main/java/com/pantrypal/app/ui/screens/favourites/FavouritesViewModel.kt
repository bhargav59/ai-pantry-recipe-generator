package com.pantrypal.app.ui.screens.favourites

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pantrypal.app.PantryPalApp
import com.pantrypal.app.data.local.entity.FavouriteEntity
import com.pantrypal.app.data.model.Recipe
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for the Favourites screen.
 * Loads saved recipes and provides removal functionality.
 */
class FavouritesViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PantryPalApp
    private val recipeRepo = app.recipeRepository

    /** List of favourite recipe entities */
    val favourites: StateFlow<List<FavouriteEntity>> = recipeRepo.getAllFavourites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Cached recipes for display */
    private val _recipes = MutableStateFlow<Map<Int, Recipe>>(emptyMap())
    val recipes: StateFlow<Map<Int, Recipe>> = _recipes.asStateFlow()

    init {
        // Load full recipe data for each favourite
        viewModelScope.launch {
            favourites.collect { favs ->
                val recipeMap = mutableMapOf<Int, Recipe>()
                for (fav in favs) {
                    val recipe = recipeRepo.getRecipeById(fav.recipeId)
                    if (recipe != null) {
                        recipeMap[fav.recipeId] = recipe
                    }
                }
                _recipes.value = recipeMap
            }
        }
    }

    fun removeFavourite(recipeId: Int) {
        viewModelScope.launch {
            recipeRepo.removeFavourite(recipeId)
        }
    }
}
