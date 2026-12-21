package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BillCollectLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = IceBlue,
    onPrimaryContainer = NavyDeep,
    secondary = SkyAccent,
    onSecondary = Color.White,
    secondaryContainer = IceBlueSoft,
    onSecondaryContainer = RoyalBlue,
    tertiary = LightBlueBright,
    onTertiary = NavyDeep,
    background = BackgroundLight,
    onBackground = TextPrimaryDark,
    surface = SurfaceWhite,
    onSurface = TextPrimaryDark,
    surfaceVariant = IceBlueSoft,
    onSurfaceVariant = TextSecondaryDark,
    outline = CardBorder,
    outlineVariant = Color(0xFFE6EDF7),
    error = StatusRed,
    onError = Color.White,
    errorContainer = StatusRedSoft,
    onErrorContainer = StatusRedDark
)

private val BillCollectDarkColorScheme = darkColorScheme(
    primary = LightBlueBright,
    onPrimary = NavyDeep,
    primaryContainer = NavyPrimary,
    onPrimaryContainer = IceBlue,
    secondary = SkyAccent,
    onSecondary = Color.White,
    secondaryContainer = SurfaceVariantDark,
    onSecondaryContainer = IceBlue,
    tertiary = LightBlueBright,
    onTertiary = NavyDeep,
    background = BackgroundDark,
    onBackground = TextPrimaryLight,
    surface = SurfaceDark,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryLight,
    outline = CardBorderDark,
    outlineVariant = Color(0xFF1D3557),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val BillCollectShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BillCollectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) BillCollectDarkColorScheme else BillCollectLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = BillCollectShapes,
        content = content
    )
}
