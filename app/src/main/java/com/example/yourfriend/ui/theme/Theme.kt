package com.example.yourfriend.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Seafoam,
    secondary = LavenderFog,
    tertiary = Ocean,
    background = Slate,
    surface = Slate,
    onPrimary = Slate,
    onBackground = Mist,
    onSurface = Mist
)

private val LightColorScheme = lightColorScheme(
    primary = SageGreen,
    secondary = Seafoam,
    tertiary = LavenderFog,
    background = WarmSand,
    surface = Color(0xFFFFFFFF),
    surfaceContainerLow = Mist,
    primaryContainer = Color(0xFFD3E9DF),
    secondaryContainer = Color(0xFFE5F3EC),
    tertiaryContainer = Color(0xFFEDEBFA),
    onPrimary = Color(0xFFFFFFFF),
    onBackground = Slate,
    onSurface = Slate
)

@Composable
fun YourFriendTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor -> if (darkTheme) DarkColorScheme else LightColorScheme
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
