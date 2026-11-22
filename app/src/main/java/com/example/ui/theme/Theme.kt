package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val HyperLuxDarkColorScheme = darkColorScheme(
    primary = GoldMetallic,
    onPrimary = Color(0xFF1E1700),
    primaryContainer = Color(0xFF382C05),
    onPrimaryContainer = GoldGlow,

    secondary = SilverPlatinum,
    onSecondary = Color(0xFF111827),
    secondaryContainer = Color(0xFF263242),
    onSecondaryContainer = PlatinumLight,

    tertiary = GoldPure,
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF4A3A0A),
    onTertiaryContainer = GoldLight,

    background = DarkTitaniumBg,
    onBackground = PlatinumLight,

    surface = DarkTitaniumSurface,
    onSurface = PlatinumLight,
    surfaceVariant = DarkTitaniumCard,
    onSurfaceVariant = SilverDark,

    outline = GoldMetallic,
    outlineVariant = DarkTitaniumBorder,

    error = CyberRed,
    onError = Color.White
)

val HyperLuxLightColorScheme = lightColorScheme(
    primary = GoldDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFF3CD),
    onPrimaryContainer = Color(0xFF473300),

    secondary = SilverSlate,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E8F0),
    onSecondaryContainer = Color(0xFF1E293B),

    tertiary = GoldDeep,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFECC0),
    onTertiaryContainer = Color(0xFF332000),

    background = LightPlatinumBg,
    onBackground = Color(0xFF0F172A),

    surface = LightPlatinumSurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = LightPlatinumCard,
    onSurfaceVariant = Color(0xFF334155),

    outline = GoldMetallic,
    outlineVariant = LightPlatinumBorder,

    error = CyberRed,
    onError = Color.White
)

@Composable
fun HyperLuxTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) HyperLuxDarkColorScheme else HyperLuxLightColorScheme

    // Smooth animated color transitions between ORO and PLATA metallic styles
    val primaryAnim = androidx.compose.animation.animateColorAsState(
        targetValue = colorScheme.primary,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 600),
        label = "primary"
    ).value

    val backgroundAnim = androidx.compose.animation.animateColorAsState(
        targetValue = colorScheme.background,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 600),
        label = "background"
    ).value

    val surfaceAnim = androidx.compose.animation.animateColorAsState(
        targetValue = colorScheme.surface,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 600),
        label = "surface"
    ).value

    val surfaceVariantAnim = androidx.compose.animation.animateColorAsState(
        targetValue = colorScheme.surfaceVariant,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 600),
        label = "surfaceVariant"
    ).value

    val animatedScheme = colorScheme.copy(
        primary = primaryAnim,
        background = backgroundAnim,
        surface = surfaceAnim,
        surfaceVariant = surfaceVariantAnim
    )

    MaterialTheme(
        colorScheme = animatedScheme,
        typography = Typography,
        content = content
    )
}
