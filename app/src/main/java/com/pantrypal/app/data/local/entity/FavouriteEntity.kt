package com.pantrypal.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for favourite/saved recipes.
 * Stores the recipe ID so it can be looked up from the JSON database.
 */
@Entity(tableName = "favourites")
data class FavouriteEntity(
    @PrimaryKey val recipeId: Int,
    val recipeName: String,
    val category: String,
    val savedTimestamp: Long = System.currentTimeMillis()
)
