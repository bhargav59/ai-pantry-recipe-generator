package com.pantrypal.app

import android.app.Application
import com.pantrypal.app.ads.AdManager
import com.pantrypal.app.billing.BillingManager
import com.pantrypal.app.data.local.AppDatabase
import com.pantrypal.app.data.local.RecipeJsonLoader
import com.pantrypal.app.data.repository.IngredientRepository
import com.pantrypal.app.data.repository.RecipeRepository
import com.pantrypal.app.domain.RecipeMatcherEngine

/**
 * Application class for PantryPal.
 * Initializes all dependencies using manual dependency injection.
 *
 * This serves as a simple service locator. For larger apps, consider Hilt/Dagger.
 */
class PantryPalApp : Application() {

    // Database
    lateinit var database: AppDatabase
        private set

    // Repositories
    lateinit var recipeRepository: RecipeRepository
        private set
    lateinit var ingredientRepository: IngredientRepository
        private set

    // Managers
    lateinit var billingManager: BillingManager
        private set
    lateinit var adManager: AdManager
        private set

    // Engine
    lateinit var recipeMatcherEngine: RecipeMatcherEngine
        private set

    override fun onCreate() {
        super.onCreate()

        // Initialize database
        database = AppDatabase.getInstance(this)

        // Initialize engine
        recipeMatcherEngine = RecipeMatcherEngine()

        // Initialize repositories
        val recipeLoader = RecipeJsonLoader(this)
        recipeRepository = RecipeRepository(
            recipeLoader = recipeLoader,
            favouriteDao = database.favouriteDao(),
            matcherEngine = recipeMatcherEngine
        )
        ingredientRepository = IngredientRepository(
            ingredientDao = database.ingredientDao()
        )

        // Initialize billing
        billingManager = BillingManager(this)
        billingManager.initialize()

        // Initialize ads
        adManager = AdManager(this)
        adManager.initialize()
    }

    override fun onTerminate() {
        super.onTerminate()
        billingManager.destroy()
    }
}
