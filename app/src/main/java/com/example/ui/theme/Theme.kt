package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ExtendedColors(
    val sidebar: Color,
    val sidebarText: Color,
    val accent: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val success: Color,
    val successSoft: Color,
    val danger: Color,
    val dangerSoft: Color,
    val border: Color,
    val muted: Color,
)

private val LightExtendedColors = ExtendedColors(
    sidebar = ForestGreen,
    sidebarText = ForestTint,
    accent = WarmGold,
    accentSoft = WarmGoldSoft,
    onAccent = OnWarmGold,
    success = SuccessGreen,
    successSoft = SuccessSoft,
    danger = DangerRed,
    dangerSoft = DangerSoft,
    border = LineBorder,
    muted = MutedText,
)

private val DarkExtendedColors = ExtendedColors(
    sidebar = ForestGreenDeep,
    sidebarText = ForestTint,
    accent = WarmGold,
    accentSoft = Color(0xFF3E3012),
    onAccent = OnWarmGold,
    success = DarkSuccess,
    successSoft = Color(0xFF143525),
    danger = DarkDanger,
    dangerSoft = Color(0xFF3D1D1A),
    border = DarkLine,
    muted = DarkMuted,
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = SoftBlue,
    onPrimaryContainer = RoyalBlue,
    secondary = ForestGreen,
    onSecondary = Color.White,
    secondaryContainer = ForestTint,
    onSecondaryContainer = ForestGreen,
    tertiary = WarmGold,
    onTertiary = OnWarmGold,
    tertiaryContainer = WarmGoldSoft,
    onTertiaryContainer = OnWarmGold,
    background = SageBg,
    onBackground = InkText,
    surface = CardWhite,
    onSurface = InkText,
    surfaceVariant = Color(0xFFEAF0EC),
    onSurfaceVariant = MutedText,
    outline = LineBorder,
    outlineVariant = Color(0xFFE0E9E4),
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerSoft,
    onErrorContainer = DangerRed,
)

private val DarkColorScheme = darkColorScheme(
    primary = RoyalBlueDark,
    onPrimary = Color(0xFF0A2442),
    primaryContainer = SoftBlueDark,
    onPrimaryContainer = RoyalBlueDark,
    secondary = Color(0xFF6BC2A4),
    onSecondary = Color(0xFF07291E),
    secondaryContainer = ForestGreen,
    onSecondaryContainer = ForestTint,
    tertiary = WarmGold,
    onTertiary = OnWarmGold,
    tertiaryContainer = Color(0xFF42310E),
    onTertiaryContainer = WarmGoldSoft,
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkCard,
    onSurface = DarkInk,
    surfaceVariant = Color(0xFF21342E),
    onSurfaceVariant = DarkMuted,
    outline = DarkLine,
    outlineVariant = Color(0xFF233730),
    error = DarkDanger,
    onError = Color(0xFF3D0E09),
    errorContainer = Color(0xFF471C17),
    onErrorContainer = DarkDanger,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

object AppTheme {
    val colors: ExtendedColors
        @Composable get() = LocalExtendedColors.current
}

@Composable
fun MediaKelasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
