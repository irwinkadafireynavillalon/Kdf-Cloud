package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Metallic Gold Spectrum
val GoldLight = Color(0xFFFFF2B2)
val GoldGlow = Color(0xFFFFDF73)
val GoldPure = Color(0xFFFFD700)
val GoldMetallic = Color(0xFFD4AF37)
val GoldDeep = Color(0xFFB8860B)
val GoldDark = Color(0xFF8B6508)
val GoldCardGlow = Color(0x33D4AF37)

// Metallic Silver & Platinum Spectrum
val PlatinumLight = Color(0xFFF8F9FA)
val SilverPlatinum = Color(0xFFE5E4E2)
val SilverMedium = Color(0xFFC0C0C0)
val SilverDark = Color(0xFF8A939E)
val SilverSlate = Color(0xFF4B5563)
val SilverBorder = Color(0x55C0C0C0)

// Alert & Status Colors (Metallic tinted)
val CyberGreen = Color(0xFF10B981)
val CyberRed = Color(0xFFEF4444)
val CyberWarning = Color(0xFFF59E0B)
val CyberCyan = Color(0xFF06B6D4)

// Dark Theme Titanium Surfaces
val DarkTitaniumBg = Color(0xFF0A0D14)
val DarkTitaniumSurface = Color(0xFF121722)
val DarkTitaniumCard = Color(0xFF18202F)
val DarkTitaniumBorder = Color(0xFF273245)

// Light Theme Silver-Marble Surfaces
val LightPlatinumBg = Color(0xFFF3F5F8)
val LightPlatinumSurface = Color(0xFFFFFFFF)
val LightPlatinumCard = Color(0xFFE9EDF3)
val LightPlatinumBorder = Color(0xFFCBD5E1)

// Metallic Gradient Brushes
val GoldMetallicBrush = Brush.horizontalGradient(
    colors = listOf(GoldGlow, GoldMetallic, GoldDeep, GoldGlow)
)

val SilverMetallicBrush = Brush.horizontalGradient(
    colors = listOf(PlatinumLight, SilverMedium, SilverPlatinum, PlatinumLight)
)

val GoldSilverDuoBrush = Brush.linearGradient(
    colors = listOf(GoldMetallic, SilverPlatinum, GoldDeep)
)

// Translucent Metallic Colors (Trasparentes color Oro y Plata)
val TranslucentGoldVeryLight = Color(0x1AD4AF37) // 10% Gold
val TranslucentGoldLight = Color(0x28D4AF37)     // 16% Gold
val TranslucentGoldMedium = Color(0x40D4AF37)    // 25% Gold
val TranslucentGoldDeep = Color(0x60B8860B)      // 38% Deep Gold
val TranslucentGoldGlow = Color(0x33FFD700)      // 20% Pure Gold Glow
val TranslucentGoldCardBg = Color(0x1F2B2005)    // Dark translucent with gold hint

val TranslucentSilverVeryLight = Color(0x1AC0C0C0) // 10% Silver
val TranslucentSilverLight = Color(0x28E5E4E2)     // 16% Platinum
val TranslucentSilverMedium = Color(0x40C0C0C0)    // 25% Silver
val TranslucentSilverBorder = Color(0x4DC0C0C0)    // 30% Silver
val TranslucentSilverCardBg = Color(0x1F1E293B)    // Dark translucent with platinum hint

val TranslucentGoldGradient = Brush.verticalGradient(
    listOf(Color(0x33FFD700), Color(0x14D4AF37), Color(0x05B8860B))
)

val TranslucentSilverGradient = Brush.verticalGradient(
    listOf(Color(0x33F8F9FA), Color(0x18E5E4E2), Color(0x08C0C0C0))
)

val TranslucentGoldSilverDuo = Brush.linearGradient(
    listOf(Color(0x2AD4AF37), Color(0x20E5E4E2), Color(0x18B8860B))
)

