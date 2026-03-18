package com.example.yourfriend

import android.os.Bundle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.yourfriend.presentation.feeling.FeelingTrackerRoute
import com.example.yourfriend.ui.theme.YourFriendTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YourFriendTheme {
                FeelingTrackerRoute()
            }
        }
    }
}
