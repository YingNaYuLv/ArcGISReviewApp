package com.yingnayulv.arcgisreview.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.yingnayulv.arcgisreview.model.ThemeMode

// GIS Teal & calm BuBeiDanCi-inspired neutral surfaces
val TealPrimary = Color(0xFF0F6B5B)
val TealPrimaryContainer = Color(0xFFE1F3EF)
val TealOnPrimaryContainer = Color(0xFF063A31)

val AmberAccent = Color(0xFFD97706)
val AmberContainer = Color(0xFFFEF3C7)
val SuccessGreen = Color(0xFF15803D)
val SuccessContainer = Color(0xFFDCFCE7)
val DangerRed = Color(0xFFDC2626)
val DangerContainer = Color(0xFFFEE2E2)
val InfoBlue = Color(0xFF2563EB)
val InfoContainer = Color(0xFFDBEAFE)

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealPrimaryContainer,
    onPrimaryContainer = TealOnPrimaryContainer,
    secondary = Color(0xFF47635E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEAF0EE),
    onSecondaryContainer = Color(0xFF1C2D2A),
    tertiary = AmberAccent,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = Color(0xFF78350F),
    background = Color(0xFFF5F8F7),
    onBackground = Color(0xFF141E1C),
    surface = Color(0xFFF5F8F7),
    onSurface = Color(0xFF141E1C),
    surfaceVariant = Color(0xFFE8EFED),
    onSurfaceVariant = Color(0xFF4D5E5A),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFCFB),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEFF4F2),
    outline = Color(0xFFCFDAD6),
    outlineVariant = Color(0xFFE1E9E6),
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerContainer,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF5EEAD4),
    onPrimary = Color(0xFF042F28),
    primaryContainer = Color(0xFF134E4A),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFFA3BEB9),
    onSecondary = Color(0xFF122320),
    secondaryContainer = Color(0xFF22302D),
    onSecondaryContainer = Color(0xFFDCEBE8),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF5C3A0E),
    onTertiaryContainer = Color(0xFFFEF3C7),
    background = Color(0xFF0F1514),
    onBackground = Color(0xFFE6EEEC),
    surface = Color(0xFF0F1514),
    onSurface = Color(0xFFE6EEEC),
    surfaceVariant = Color(0xFF1F2B28),
    onSurfaceVariant = Color(0xFFA2B3AE),
    surfaceContainerLowest = Color(0xFF0B100F),
    surfaceContainerLow = Color(0xFF151D1B),
    surfaceContainer = Color(0xFF192220),
    surfaceContainerHigh = Color(0xFF212C29),
    outline = Color(0xFF31403C),
    outlineVariant = Color(0xFF25322E),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF5C1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 22.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 25.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun ArcGISReviewTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
