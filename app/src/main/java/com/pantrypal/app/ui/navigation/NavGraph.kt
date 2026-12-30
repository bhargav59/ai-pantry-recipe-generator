package com.pantrypal.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pantrypal.app.PantryPalApp
import com.pantrypal.app.ui.screens.detail.RecipeDetailScreen
import com.pantrypal.app.ui.screens.favourites.FavouritesScreen
import com.pantrypal.app.ui.screens.home.HomeScreen
import com.pantrypal.app.ui.screens.home.HomeViewModel
import com.pantrypal.app.ui.screens.results.ResultsScreen
import com.pantrypal.app.ui.screens.scan.ScanScreen
import com.pantrypal.app.ui.screens.scan.ScanViewModel
import com.pantrypal.app.ui.screens.settings.SettingsScreen
import com.pantrypal.app.ui.theme.DarkBackground
import com.pantrypal.app.ui.theme.DarkSurface
import com.pantrypal.app.ui.theme.PantryGreen
import com.pantrypal.app.ui.theme.TextSecondary
import androidx.lifecycle.viewmodel.compose.viewModel

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Scan : Screen("scan")
    object Results : Screen("results/{ingredients}") {
        fun createRoute(ingredients: List<String>) = "results/${ingredients.joinToString(",")}"
    }
    object Detail : Screen("detail/{recipeId}") {
        fun createRoute(recipeId: Int) = "detail/$recipeId"
    }
    object Favourites : Screen("favourites")
    object Settings : Screen("settings")
}

@Composable
fun AppNavigation(app: PantryPalApp) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BottomNavigationBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                val homeViewModel: HomeViewModel = viewModel()
                HomeScreen(
                    viewModel = homeViewModel,
                    onFindRecipes = { ingredients ->
                        navController.navigate(Screen.Results.createRoute(ingredients))
                    },
                    onScanItems = {
                        navController.navigate(Screen.Scan.route)
                    }
                )
            }
            
            composable(Screen.Scan.route) {
                val scanViewModel: ScanViewModel = viewModel()
                ScanScreen(
                    viewModel = scanViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onIngredientsAdded = { newIngredients ->
                        // Pass ingredients back
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("scanned_ingredients", newIngredients)
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = Screen.Results.route,
                arguments = listOf(navArgument("ingredients") { type = NavType.StringType })
            ) { backStackEntry ->
                val ingredientsStr = backStackEntry.arguments?.getString("ingredients") ?: ""
                val ingredients = ingredientsStr.split(",").filter { it.isNotBlank() }
                
                ResultsScreen(
                    ingredientNames = ingredients,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToRecipe = { id ->
                        navController.navigate(Screen.Detail.createRoute(id))
                    }
                )
            }

            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument("recipeId") { type = NavType.IntType })
            ) { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getInt("recipeId") ?: 0
                RecipeDetailScreen(
                    recipeId = recipeId,
                    userIngredients = emptyList(), // Pass from previous screen or viewmodel if needed
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Favourites.route) {
                FavouritesScreen(
                    onNavigateToRecipe = { id ->
                        navController.navigate(Screen.Detail.createRoute(id))
                    }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(app = app)
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Hide bottom bar on nested screens
    val hideBottomBarRoutes = listOf(
        Screen.Scan.route,
        Screen.Results.route,
        Screen.Detail.route
    )
    
    if (currentRoute == null || hideBottomBarRoutes.any { currentRoute.startsWith(it.substringBefore("/")) }) {
        return
    }

    NavigationBar(
        containerColor = DarkSurface,
        contentColor = TextSecondary
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home") },
            selected = currentRoute == Screen.Home.route,
            onClick = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PantryGreen,
                selectedTextColor = PantryGreen,
                indicatorColor = DarkBackground
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Favorite, contentDescription = "Favourites") },
            label = { Text("Favourites") },
            selected = currentRoute == Screen.Favourites.route,
            onClick = {
                navController.navigate(Screen.Favourites.route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PantryGreen,
                selectedTextColor = PantryGreen,
                indicatorColor = DarkBackground
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
            label = { Text("Settings") },
            selected = currentRoute == Screen.Settings.route,
            onClick = {
                navController.navigate(Screen.Settings.route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PantryGreen,
                selectedTextColor = PantryGreen,
                indicatorColor = DarkBackground
            )
        )
    }
}
