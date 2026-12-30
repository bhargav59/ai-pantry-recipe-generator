package com.pantrypal.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for user-saved ingredients in the pantry.
 * Persists across sessions so users don't need to re-enter.
 */
@Entity(tableName = "ingredients")
data class IngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val addedTimestamp: Long = System.currentTimeMillis()
)
