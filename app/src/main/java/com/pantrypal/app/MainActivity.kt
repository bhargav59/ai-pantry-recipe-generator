package com.pantrypal.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.pantrypal.app.ui.navigation.AppNavigation
import com.pantrypal.app.ui.theme.PantryPalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen before super.onCreate()
        installSplashScreen()
        
        super.onCreate(savedInstanceState)
        
        val app = application as PantryPalApp

        setContent {
            PantryPalTheme {
                AppNavigation(app = app)
            }
        }
    }
}
