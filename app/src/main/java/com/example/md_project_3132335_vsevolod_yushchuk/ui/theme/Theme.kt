package com.example.md_project_3132335_vsevolod_yushchuk.ui.theme


// Vsevolod Yushchuk
// 3132335

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Dark wood colours
private val WoodBackground = Color(0xFF1B120D)
private val WoodSurface = Color(0xFF2D1E16)
private val WoodSurfaceVariant = Color(0xFF3B2A20)

// Gold colours
private val AntiqueGold = Color(0xFFD4AF37)
private val SoftGold = Color(0xFFE6C35C)
private val DarkGold = Color(0xFF9A6E17)

// Text
private val Cream = Color(0xFFF6E7C7)

private val LightColors = lightColorScheme(

    primary = AntiqueGold,
    secondary = SoftGold,

    background = Color(0xFFF5EFE6),
    surface = Color(0xFFFFFBF4),

    onPrimary = Color.Black,
    onBackground = WoodBackground,
    onSurface = WoodBackground
)

private val DarkColors = darkColorScheme(

    primary = AntiqueGold,
    secondary = SoftGold,

    background = WoodBackground,
    surface = WoodSurface,
    surfaceVariant = WoodSurfaceVariant,

    outline = DarkGold,

    onPrimary = WoodBackground,
    onBackground = Cream,
    onSurface = Cream,
    onSurfaceVariant = Cream
)

@Composable
fun VisualNovelTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        content = content
    )
}