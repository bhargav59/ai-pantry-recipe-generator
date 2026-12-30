package com.pantrypal.app.ui.screens.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pantrypal.app.PantryPalApp
import com.pantrypal.app.data.local.entity.IngredientEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for the Home screen.
 * Manages the ingredient input, list, and triggers recipe search.
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PantryPalApp
    private val ingredientRepo = app.ingredientRepository
    val isProUser = app.billingManager.isProUser

    /** Current list of user ingredients */
    val ingredients: StateFlow<List<IngredientEntity>> = ingredientRepo.getAllIngredients()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Current text in the input field */
    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    /** Error message for input validation */
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    /** Loading state */
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /** Maximum ingredients for free tier */
    val maxFreeIngredients = 5

    fun updateInputText(text: String) {
        _inputText.value = text
        _errorMessage.value = null
    }

    /**
     * Adds the current input text as an ingredient.
     * Validates for duplicates and free tier limits.
     */
    fun addIngredient() {
        val text = _inputText.value.trim()
        if (text.isBlank()) return

        viewModelScope.launch {
            // Check free tier limit
            if (!isProUser.value && ingredientRepo.getCount() >= maxFreeIngredients) {
                _errorMessage.value = "Free tier limited to $maxFreeIngredients ingredients. Upgrade to Pro for unlimited!"
                return@launch
            }

            val added = ingredientRepo.addIngredient(text)
            if (added) {
                _inputText.value = ""
                _errorMessage.value = null
            } else {
                _errorMessage.value = "\"$text\" is already in your list"
            }
        }
    }

    /**
     * Adds multiple ingredients from OCR scan results.
     */
    fun addIngredientsFromScan(names: List<String>) {
        viewModelScope.launch {
            val limit = if (isProUser.value) Int.MAX_VALUE else maxFreeIngredients
            val currentCount = ingredientRepo.getCount()
            val available = (limit - currentCount).coerceAtLeast(0)

            val toAdd = names.take(available)
            ingredientRepo.addIngredients(toAdd)

            if (toAdd.size < names.size && !isProUser.value) {
                _errorMessage.value = "Only added ${toAdd.size}/${names.size} items (free limit reached)"
            }
        }
    }

    fun removeIngredient(ingredient: IngredientEntity) {
        viewModelScope.launch {
            ingredientRepo.removeIngredient(ingredient)
        }
    }

    fun clearAllIngredients() {
        viewModelScope.launch {
            ingredientRepo.clearAll()
        }
    }
}
