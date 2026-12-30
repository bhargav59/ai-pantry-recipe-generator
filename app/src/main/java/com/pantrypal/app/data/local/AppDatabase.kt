package com.pantrypal.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.pantrypal.app.data.local.dao.FavouriteDao
import com.pantrypal.app.data.local.dao.IngredientDao
import com.pantrypal.app.data.local.entity.FavouriteEntity
import com.pantrypal.app.data.local.entity.IngredientEntity

/**
 * Room database for PantryPal.
 * Stores user's pantry ingredients and favourite recipes.
 * Uses singleton pattern to prevent multiple database instances.
 */
@Database(
    entities = [IngredientEntity::class, FavouriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun ingredientDao(): IngredientDao
    abstract fun favouriteDao(): FavouriteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Returns the singleton database instance, creating it if necessary.
         * Thread-safe via double-check locking.
         */
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pantrypal_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
