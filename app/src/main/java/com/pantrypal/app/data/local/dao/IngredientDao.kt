package com.pantrypal.app.data.local.dao

import androidx.room.*
import com.pantrypal.app.data.local.entity.IngredientEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for pantry ingredients.
 * Provides reactive flows for observing ingredient changes.
 */
@Dao
interface IngredientDao {

    @Query("SELECT * FROM ingredients ORDER BY addedTimestamp DESC")
    fun getAllIngredients(): Flow<List<IngredientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ingredient: IngredientEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(ingredients: List<IngredientEntity>)

    @Delete
    suspend fun delete(ingredient: IngredientEntity)

    @Query("DELETE FROM ingredients")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM ingredients")
    suspend fun getCount(): Int

    @Query("SELECT * FROM ingredients WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun findByName(name: String): IngredientEntity?
}
