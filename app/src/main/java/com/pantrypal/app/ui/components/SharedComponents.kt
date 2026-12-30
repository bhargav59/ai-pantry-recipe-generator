package com.pantrypal.app.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pantrypal.app.data.model.RecipeMatch
import com.pantrypal.app.ui.theme.*

/**
 * Ingredient chip with remove button.
 * Used on the Home screen to show added ingredients.
 */
@Composable
fun IngredientChip(
    name: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = DarkSurfaceVariant,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            PantryGreen.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "🥬",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = name,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Remove $name",
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .clickable { onRemove() },
                tint = TextSecondary
            )
        }
    }
}

/**
 * Recipe card for the results list.
 * Shows recipe name, match percentage badge, category, time, and favourite button.
 */
@Composable
fun RecipeCard(
    match: RecipeMatch,
    isFavourite: Boolean,
    isChefSpecialLocked: Boolean = false,
    onClick: () -> Unit,
    onFavouriteClick: () -> Unit,
    onWatchAdClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val matchColor = when {
        match.matchPercentage >= 80 -> MatchExcellent
        match.matchPercentage >= 60 -> MatchGood
        match.matchPercentage >= 40 -> MatchFair
        else -> MatchLow
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkCard
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Top row: Category badge + favourite
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Category badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PantryGreen.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = match.recipe.category,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = PantryGreenLight
                        )
                    }

                    // Favourite button
                    IconButton(
                        onClick = onFavouriteClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavourite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavourite) "Remove favourite" else "Add favourite",
                            tint = if (isFavourite) PantryRed else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Recipe name
                Text(
                    text = match.recipe.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Chef's special badge
                if (match.recipe.isChefSpecial) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    listOf(ChefSpecialStart, ChefSpecialEnd)
                                ),
                                RoundedCornerShape(8.dp)
                            )
                    ) {
                        Text(
                            text = "🌟 Chef's Special",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = DarkBackground
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Info row: time + servings + match count
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Time
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = TextSecondary
                        )
                        Text(
                            text = "${match.recipe.totalTime} min",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    // Servings
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.People,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = TextSecondary
                        )
                        Text(
                            text = "${match.recipe.servings} servings",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    // Difficulty
                    Text(
                        text = match.recipe.difficulty,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Ingredient match info
                Text(
                    text = "Uses ${match.matchedIngredients.size} of your ingredients" +
                            if (match.missingIngredients.isNotEmpty())
                                " • ${match.missingIngredients.size} more needed"
                            else " • You have everything!",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                // Watch ad button for locked chef's specials
                if (isChefSpecialLocked && onWatchAdClick != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onWatchAdClick,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PantryOrange
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Watch Ad to Unlock",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Match percentage badge (top-right corner)
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp, end = 48.dp),
                shape = RoundedCornerShape(12.dp),
                color = matchColor.copy(alpha = 0.15f),
                border = androidx.compose.foundation.BorderStroke(1.dp, matchColor.copy(alpha = 0.3f))
            ) {
                Text(
                    text = "${match.matchPercentage}%",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = matchColor
                )
            }
        }
    }
}

/**
 * Empty state composable with icon, title, and description.
 */
@Composable
fun EmptyState(
    icon: @Composable () -> Unit,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon()
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        if (action != null) {
            Spacer(modifier = Modifier.height(24.dp))
            action()
        }
    }
}

/**
 * Animated loading indicator with pulsing food emoji.
 */
@Composable
fun PantryLoadingIndicator(
    modifier: Modifier = Modifier,
    text: String = "Finding recipes…"
) {
    val infiniteTransition = rememberInfiniteTransition(label = "loading")
    val animAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "🍳",
            style = MaterialTheme.typography.displayLarge,
            modifier = Modifier.graphicsLayer(alpha = animAlpha)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .clip(RoundedCornerShape(4.dp)),
            color = PantryGreen,
            trackColor = DarkSurfaceVariant
        )
    }
}

/**
 * Gradient header section used at top of screens.
 */
@Composable
fun GradientHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        GradientGreenStart.copy(alpha = 0.3f),
                        DarkBackground
                    )
                )
            )
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }
        }
    }
}
