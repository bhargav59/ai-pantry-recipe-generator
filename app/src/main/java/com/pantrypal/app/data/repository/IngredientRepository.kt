package com.pantrypal.app.data.repository

import com.pantrypal.app.data.local.dao.IngredientDao
import com.pantrypal.app.data.local.entity.IngredientEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing user's pantry ingredients.
 * Wraps the Room DAO with business logic.
 */
class IngredientRepository(
    private val ingredientDao: IngredientDao
) {

    fun getAllIngredients(): Flow<List<IngredientEntity>> = ingredientDao.getAllIngredients()

    /**
     * Adds an ingredient if it doesn't already exist (case-insensitive).
     * @return true if added, false if already exists
     */
    suspend fun addIngredient(name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return false

        val existing = ingredientDao.findByName(trimmed)
        if (existing != null) return false

        ingredientDao.insert(IngredientEntity(name = trimmed))
        return true
    }

    /**
     * Adds multiple ingredients at once (from OCR scan).
     * Skips duplicates.
     */
    suspend fun addIngredients(names: List<String>) {
        val entities = names
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .filter { ingredientDao.findByName(it) == null }
            .map { IngredientEntity(name = it) }

        ingredientDao.insertAll(entities)
    }

    suspend fun removeIngredient(ingredient: IngredientEntity) {
        ingredientDao.delete(ingredient)
    }

    suspend fun clearAll() {
        ingredientDao.deleteAll()
    }

    suspend fun getCount(): Int = ingredientDao.getCount()
}
