package com.pantrypal.app.ui.screens.results

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pantrypal.app.ui.components.PantryLoadingIndicator
import com.pantrypal.app.ui.components.RecipeCard
import com.pantrypal.app.ui.theme.DarkBackground
import com.pantrypal.app.ui.theme.TextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    ingredientNames: List<String>,
    onNavigateBack: () -> Unit,
    onNavigateToRecipe: (Int) -> Unit,
    viewModel: ResultsViewModel = viewModel()
) {
    val matches by viewModel.matches.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val favouriteIds by viewModel.favouriteIds.collectAsState()
    val isProUser by viewModel.isProUser.collectAsState()

    LaunchedEffect(ingredientNames) {
        viewModel.findMatches(ingredientNames)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recipe Matches") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = TextPrimary
                )
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        if (isLoading) {
            PantryLoadingIndicator(modifier = Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(DarkBackground),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(matches) { match ->
                    val isLockedSpecial = match.recipe.isChefSpecial && !viewModel.isSpecialUnlocked(match.recipe.id)
                    RecipeCard(
                        match = match,
                        isFavourite = favouriteIds.contains(match.recipe.id),
                        isChefSpecialLocked = isLockedSpecial,
                        onClick = {
                            if (!isLockedSpecial) {
                                onNavigateToRecipe(match.recipe.id)
                            }
                        },
                        onFavouriteClick = { viewModel.toggleFavourite(match) },
                        onWatchAdClick = if (isLockedSpecial) {
                            { viewModel.unlockChefSpecial(match.recipe.id) }
                        } else null
                    )
                }
            }
        }
    }
}
