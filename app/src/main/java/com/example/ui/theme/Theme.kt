package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val ColorOnStudyDark = androidx.compose.ui.graphics.Color(0xFF06281E)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPc,
    onPrimary = DarkBg,
    secondary = DarkStudy,
    onSecondary = ColorOnStudyDark,
    tertiary = DarkHome,
    background = DarkBg,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = DarkBorder,
    error = DarkDanger,
    onError = DarkBg,
)

private val LightColorScheme = lightColorScheme(
    primary = LightPc,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = LightStudy,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    tertiary = LightHome,
    background = LightBg,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightMuted,
    outline = LightBorder,
    error = LightDanger,
    onError = androidx.compose.ui.graphics.Color.White,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun WeeklyTrackerTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkTrackerColors else LightTrackerColors

    CompositionLocalProvider(
        LocalTrackerColors provides extendedColors,
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}
