package com.media.downloader.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.media.downloader.R

val MediaLinkMint = Color(0xFF70E3C2)
val MediaLinkCyan = Color(0xFF70E3C2)
val MediaLinkGreen = Color(0xFF238F77)

private val DarkColors = darkColorScheme(
    primary = MediaLinkMint, onPrimary = Color(0xFF09251D),
    primaryContainer = Color(0xFF17392F), onPrimaryContainer = Color(0xFFB5F7E1),
    secondary = Color(0xFF9AC9BB), onSecondary = Color(0xFF153329),
    secondaryContainer = Color(0xFF203B34), onSecondaryContainer = Color(0xFFC8EFE1),
    tertiary = Color(0xFFADBCDB), onTertiary = Color(0xFF19273C),
    background = Color(0xFF0B1012), onBackground = Color(0xFFF0F6F4),
    surface = Color(0xFF141C1F), onSurface = Color(0xFFF0F6F4),
    surfaceVariant = Color(0xFF202C30), onSurfaceVariant = Color(0xFFB0C0BF),
    outline = Color(0xFF35484A), outlineVariant = Color(0xFF293A3C),
    surfaceTint = Color(0xFF70E3C2),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF006B54), onPrimary = Color.White,
    primaryContainer = Color(0xFFCBF4E5), onPrimaryContainer = Color(0xFF063E30),
    secondary = Color(0xFF37675B), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6EFE6), onSecondaryContainer = Color(0xFF163E33),
    tertiary = Color(0xFF4B607F), onTertiary = Color.White,
    background = Color(0xFFF4F7F6), onBackground = Color(0xFF162321),
    surface = Color.White, onSurface = Color(0xFF162321),
    surfaceVariant = Color(0xFFE5EEEB), onSurfaceVariant = Color(0xFF455A54),
    outline = Color(0xFFBCCEC7), outlineVariant = Color(0xFFD5E1DC),
    error = Color(0xFFB3261E)
)

private val MediaLinkShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

private fun mediaLinkTypography(arabic: Boolean): Typography {
    val family = if (arabic) FontFamily(
        Font(R.font.noto_arabic_regular, FontWeight.Normal),
        Font(R.font.noto_arabic_bold, FontWeight.Bold)
    ) else FontFamily.SansSerif
    fun style(size: Int, height: Int, bold: Boolean = false) = TextStyle(
        fontFamily = family, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        fontSize = size.sp, lineHeight = height.sp, letterSpacing = 0.sp
    )
    return Typography(
        displayLarge = style(48, 66, true), displayMedium = style(40, 56, true),
        displaySmall = style(32, 48, true), headlineLarge = style(28, 42, true),
        headlineMedium = style(25, 38, true), headlineSmall = style(23, 34, true),
        titleLarge = style(20, 30, true), titleMedium = style(16, 26, true),
        titleSmall = style(14, 23, true), bodyLarge = style(16, 27),
        bodyMedium = style(14, 24), bodySmall = style(12, 21),
        labelLarge = style(14, 22, true), labelMedium = style(12, 20),
        labelSmall = style(11, 19)
    )
}

@Composable
fun MediaLinkTheme(theme: String, language: String = "en", content: @Composable () -> Unit) {
    val dark = when (theme) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val view = LocalView.current
    val typography = remember(language) { mediaLinkTypography(language in setOf("ar", "fa", "ur")) }
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors,
        typography = typography, shapes = MediaLinkShapes, content = content)
}
