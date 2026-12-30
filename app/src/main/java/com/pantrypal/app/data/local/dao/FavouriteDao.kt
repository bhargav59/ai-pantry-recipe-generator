package com.pantrypal.app.data.local.dao

import androidx.room.*
import com.pantrypal.app.data.local.entity.FavouriteEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for favourite recipes.
 * Provides reactive flows for observing favourite changes.
 */
@Dao
interface FavouriteDao {

    @Query("SELECT * FROM favourites ORDER BY savedTimestamp DESC")
    fun getAllFavourites(): Flow<List<FavouriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favourite: FavouriteEntity)

    @Delete
    suspend fun delete(favourite: FavouriteEntity)

    @Query("DELETE FROM favourites WHERE recipeId = :recipeId")
    suspend fun deleteByRecipeId(recipeId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favourites WHERE recipeId = :recipeId)")
    fun isFavourite(recipeId: Int): Flow<Boolean>

    @Query("SELECT recipeId FROM favourites")
    fun getAllFavouriteIds(): Flow<List<Int>>
}
