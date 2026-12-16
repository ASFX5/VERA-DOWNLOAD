package com.vera.downloader.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val VeraPink = Color(0xFF91A1FF)
val VeraCyan = Color(0xFF5DD7BA)
val VeraPurple = Color(0xFF6678DC)

private val DarkColors = darkColorScheme(
    primary = VeraPink,
    onPrimary = Color(0xFF10152B),
    primaryContainer = Color(0xFF252E50),
    onPrimaryContainer = Color(0xFFE1E5FF),
    secondary = VeraCyan,
    onSecondary = Color(0xFF003733),
    background = Color(0xFF090D15),
    onBackground = Color(0xFFF4F4F7),
    surface = Color(0xFF131B2A),
    onSurface = Color(0xFFF4F4F7),
    surfaceVariant = Color(0xFF202B3E),
    onSurfaceVariant = Color(0xFFB9B9C3),
    outline = Color(0xFF35425A),
    error = Color(0xFFFF6B6B)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF4658B8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDFE4FF),
    onPrimaryContainer = Color(0xFF101A4C),
    secondary = Color(0xFF00897B),
    onSecondary = Color.White,
    background = Color(0xFFF5F7FC),
    onBackground = Color(0xFF1B1B1F),
    surface = Color.White,
    onSurface = Color(0xFF1B1B1F),
    surfaceVariant = Color(0xFFE5EAF5),
    onSurfaceVariant = Color(0xFF5A5A63),
    outline = Color(0xFFCCD4E5),
    error = Color(0xFFB3261E)
)

@Composable
fun VeraTheme(theme: String, content: @Composable () -> Unit) {
    val dark = when (theme) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content
    )
}
