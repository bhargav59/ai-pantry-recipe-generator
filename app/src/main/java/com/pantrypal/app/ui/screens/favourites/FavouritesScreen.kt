package com.pantrypal.app.ui.screens.favourites

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pantrypal.app.data.model.RecipeMatch
import com.pantrypal.app.ui.components.GradientHeader
import com.pantrypal.app.ui.components.RecipeCard
import com.pantrypal.app.ui.theme.DarkBackground
import com.pantrypal.app.ui.theme.TextPrimary
import com.pantrypal.app.ui.theme.TextSecondary

@Composable
fun FavouritesScreen(
    onNavigateToRecipe: (Int) -> Unit,
    viewModel: FavouritesViewModel = viewModel()
) {
    val favourites by viewModel.favourites.collectAsState()
    val recipes by viewModel.recipes.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        GradientHeader(
            title = "My Favourites",
            subtitle = "Your saved recipes"
        )

        if (favourites.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("❤️", style = MaterialTheme.typography.displayLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "No saved recipes yet.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(favourites) { fav ->
                    val recipe = recipes[fav.recipeId]
                    if (recipe != null) {
                        RecipeCard(
                            match = RecipeMatch(recipe, emptyList(), emptyList(), 1.0f),
                            isFavourite = true,
                            onClick = { onNavigateToRecipe(recipe.id) },
                            onFavouriteClick = { viewModel.removeFavourite(recipe.id) }
                        )
                    }
                }
            }
        }
    }
}
