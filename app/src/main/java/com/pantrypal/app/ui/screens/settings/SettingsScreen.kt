package com.pantrypal.app.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pantrypal.app.PantryPalApp
import com.pantrypal.app.ui.components.GradientHeader
import com.pantrypal.app.ui.theme.*

@Composable
fun SettingsScreen(
    app: PantryPalApp
) {
    val billingManager = app.billingManager
    val isProUser by billingManager.isProUser.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        GradientHeader(
            title = "Settings"
        )

        Column(modifier = Modifier.padding(16.dp)) {
            // Pro Status
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = PantryAmber)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Pro Status",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (isProUser) {
                        Text("✅ Pro Active - Enjoy unlimited scans & no ads!", color = PantryGreen)
                    } else {
                        Text("Free Tier Active", color = TextSecondary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { /* In production, call billingManager to launch flow */ },
                            colors = ButtonDefaults.buttonColors(containerColor = PantryOrange)
                        ) {
                            Text("Upgrade to Pro - $2.99/mo")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Other Settings Links
            Text("About", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Version 1.0.0", color = TextSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Terms & Privacy Policy", color = PantryGreen)
        }
    }
}
