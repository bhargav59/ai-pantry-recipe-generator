package com.pantrypal.app.ui.screens.scan

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * ViewModel for the OCR Scan screen.
 * Uses Google ML Kit Text Recognition to detect ingredients from camera images.
 */
class ScanViewModel(application: Application) : AndroidViewModel(application) {

    /** List of detected ingredient names from OCR */
    private val _detectedIngredients = MutableStateFlow<List<String>>(emptyList())
    val detectedIngredients: StateFlow<List<String>> = _detectedIngredients.asStateFlow()

    /** Selected ingredients (user can deselect false positives) */
    private val _selectedIngredients = MutableStateFlow<Set<String>>(emptySet())
    val selectedIngredients: StateFlow<Set<String>> = _selectedIngredients.asStateFlow()

    /** Processing state */
    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    /** Error message */
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Common food/ingredient keywords for filtering OCR results
    private val commonIngredients = setOf(
        "salt", "pepper", "sugar", "flour", "butter", "oil", "water", "milk", "egg", "eggs",
        "chicken", "beef", "pork", "fish", "rice", "pasta", "bread", "cheese", "cream",
        "onion", "garlic", "tomato", "potato", "carrot", "celery", "broccoli", "spinach",
        "lettuce", "cucumber", "bell pepper", "mushroom", "corn", "beans", "peas",
        "apple", "banana", "lemon", "lime", "orange", "strawberry", "blueberry",
        "yogurt", "sour cream", "mayonnaise", "ketchup", "mustard", "soy sauce",
        "vinegar", "olive oil", "vegetable oil", "coconut oil", "honey", "maple syrup",
        "cinnamon", "cumin", "paprika", "oregano", "basil", "thyme", "rosemary",
        "ginger", "turmeric", "chili", "bay leaf", "vanilla", "cocoa", "chocolate",
        "bacon", "ham", "sausage", "shrimp", "salmon", "tuna", "tofu",
        "avocado", "mango", "pineapple", "coconut", "almond", "walnut", "peanut",
        "oats", "cereal", "noodles", "tortilla", "wrap", "bun"
    )

    /**
     * Processes a captured bitmap image through ML Kit Text Recognition.
     * Filters detected text against known ingredient names.
     */
    fun processImage(bitmap: Bitmap) {
        viewModelScope.launch {
            _isProcessing.value = true
            _error.value = null

            try {
                val image = InputImage.fromBitmap(bitmap, 0)
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                val result = recognizer.process(image).await()

                val detectedText = result.text
                if (detectedText.isBlank()) {
                    _error.value = "No text detected. Try again with better lighting."
                    _detectedIngredients.value = emptyList()
                    return@launch
                }

                // Parse and filter detected words
                val words = detectedText
                    .split("\n", ",", "·", "•", "-", "|")
                    .map { it.trim().lowercase() }
                    .filter { it.length > 2 }
                    .distinct()

                // Match against known ingredients
                val matched = words.filter { word ->
                    commonIngredients.any { ingredient ->
                        word.contains(ingredient) || ingredient.contains(word)
                    }
                }.map { it.replaceFirstChar { c -> c.uppercase() } }

                _detectedIngredients.value = matched
                _selectedIngredients.value = matched.toSet()

            } catch (e: Exception) {
                _error.value = "Failed to process image: ${e.localizedMessage}"
                _detectedIngredients.value = emptyList()
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun toggleIngredientSelection(ingredient: String) {
        val current = _selectedIngredients.value.toMutableSet()
        if (ingredient in current) {
            current.remove(ingredient)
        } else {
            current.add(ingredient)
        }
        _selectedIngredients.value = current
    }

    fun getSelectedList(): List<String> = _selectedIngredients.value.toList()

    fun clearResults() {
        _detectedIngredients.value = emptyList()
        _selectedIngredients.value = emptySet()
        _error.value = null
    }
}
