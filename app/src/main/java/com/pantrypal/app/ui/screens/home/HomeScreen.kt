package com.pantrypal.app.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pantrypal.app.ui.components.GradientHeader
import com.pantrypal.app.ui.components.IngredientChip
import com.pantrypal.app.ui.theme.*

/**
 * Home screen — The main ingredient input screen.
 *
 * Features:
 * - Text input field for adding ingredients
 * - Ingredient chips with remove capability
 * - "Find Recipes" button to navigate to results
 * - "Scan Items" button to navigate to OCR camera
 * - Free tier ingredient count indicator
 *
 * @param onFindRecipes Callback when user taps Find Recipes with ingredient names
 * @param onScanItems Callback when user taps Scan Items
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    onFindRecipes: (List<String>) -> Unit,
    onScanItems: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val ingredients by viewModel.ingredients.collectAsState()
    val inputText by viewModel.inputText.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isProUser by viewModel.isProUser.collectAsState()
    val focusManager = LocalFocusManager.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentPadding = PaddingValues(bottom = 100.dp) // space for bottom nav
    ) {
        // Header
        item {
            GradientHeader(
                title = "What's in your\npantry?",
                subtitle = "Add ingredients and discover recipes"
            )
        }

        // Input Section
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                // Input field with add button
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { viewModel.updateInputText(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "Type an ingredient…",
                            color = TextTertiary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = PantryGreen
                        )
                    },
                    trailingIcon = {
                        if (inputText.isNotBlank()) {
                            IconButton(onClick = { viewModel.addIngredient() }) {
                                Icon(
                                    imageVector = Icons.Filled.AddCircle,
                                    contentDescription = "Add ingredient",
                                    tint = PantryGreen,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            viewModel.addIngredient()
                            focusManager.clearFocus()
                        }
                    ),
                    singleLine = true,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PantryGreen,
                        unfocusedBorderColor = DarkSurfaceVariant,
                        cursorColor = PantryGreen,
                        focusedContainerColor = DarkSurface,
                        unfocusedContainerColor = DarkSurface
                    )
                )

                // Error message
                AnimatedVisibility(visible = errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = PantryOrange,
                        modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                    )
                }

                // Free tier indicator
                if (!isProUser) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = TextTertiary
                        )
                        Text(
                            text = "Free: ${ingredients.size} / ${viewModel.maxFreeIngredients} ingredients",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextTertiary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Ingredients List
        item {
            if (ingredients.isNotEmpty()) {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    // Section header with clear button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Your Ingredients (${ingredients.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(onClick = { viewModel.clearAllIngredients() }) {
                            Text(
                                text = "Clear All",
                                color = PantryRed.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Flow layout for ingredient chips
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ingredients.forEach { ingredient ->
                            IngredientChip(
                                name = ingredient.name,
                                onRemove = { viewModel.removeIngredient(ingredient) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            } else {
                // Empty state
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🍎🥕🧄",
                        style = MaterialTheme.typography.displayLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Add some ingredients to get started!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
            }
        }

        // Action Buttons
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Find Recipes Button (gradient)
                Button(
                    onClick = {
                        if (ingredients.isNotEmpty()) {
                            onFindRecipes(ingredients.map { it.name })
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = ingredients.isNotEmpty(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PantryGreen,
                        disabledContainerColor = DarkSurfaceVariant
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.RestaurantMenu,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Find Recipes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Scan Items Button (outlined)
                OutlinedButton(
                    onClick = onScanItems,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = Brush.horizontalGradient(
                            listOf(PantryGreen, PantryOrange)
                        )
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        contentDescription = null,
                        tint = PantryGreen,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Scan Items",
                        style = MaterialTheme.typography.titleMedium,
                        color = PantryGreen,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Quick suggestions
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Quick Add",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))

                val quickIngredients = listOf(
                    "🥚 Eggs", "🧈 Butter", "🥛 Milk", "🧅 Onion",
                    "🧄 Garlic", "🍅 Tomato", "🧂 Salt", "🫑 Pepper",
                    "🍚 Rice", "🍗 Chicken", "🥔 Potato", "🧀 Cheese"
                )

FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickIngredients.forEach { item ->
                        val name = item.substringAfter(" ")
                        SuggestionChip(
                            onClick = {
                                viewModel.updateInputText(name)
                                viewModel.addIngredient()
                            },
                            label = {
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = DarkSurfaceVariant,
                                labelColor = TextSecondary
                            ),
                            border = SuggestionChipDefaults.suggestionChipBorder(
                                enabled = true,
                                borderColor = DarkSurfaceElevated,
                                disabledBorderColor = DarkSurfaceElevated.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }
        }
    }
}
