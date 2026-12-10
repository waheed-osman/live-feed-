package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NileDarkColorScheme = darkColorScheme(
    primary = NileGold,
    onPrimary = MidnightVoid,
    primaryContainer = Color(0xFF33250B),
    onPrimaryContainer = NileGoldLight,
    secondary = BroadcastTeal,
    onSecondary = MidnightVoid,
    secondaryContainer = Color(0xFF0D3330),
    onSecondaryContainer = BroadcastTeal,
    tertiary = LiveCrimson,
    onTertiary = Color.White,
    background = MidnightVoid,
    onBackground = TextPrimary,
    surface = MidnightNavy,
    onSurface = TextPrimary,
    surfaceVariant = MidnightSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = MidnightVoid,
    surfaceContainerLow = MidnightNavy,
    surfaceContainer = MidnightSurface,
    surfaceContainerHigh = MidnightElevated,
    surfaceContainerHighest = Color(0xFF233258),
    outline = MidnightBorder,
    outlineVariant = Color(0xFF1E2945),
    error = LiveCrimson,
    onError = Color.White
)

private val NileLightColorScheme = lightColorScheme(
    primary = NileGoldDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFF0D4),
    onPrimaryContainer = Color(0xFF3D2500),
    secondary = BroadcastTealDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF042F2E),
    tertiary = LiveCrimson,
    onTertiary = Color.White,
    background = LightSurfaceBg,
    onBackground = LightTextPrimary,
    surface = LightSurfaceCard,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0),
    error = LiveCrimson,
    onError = Color.White
)

val NileShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NileLiveTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NileDarkColorScheme else NileLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = NileTypography,
        shapes = NileShapes,
        content = content
    )
}
