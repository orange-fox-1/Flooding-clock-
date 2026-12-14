package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// HyperOS-inspired signature palette
val HyperBlue = Color(0xFF0D84FF)
val HyperBlueLight = Color(0xFF4BA3FF)
val HyperBlueDark = Color(0xFF0060D1)
val HyperCyan = Color(0xFF00B8D9)
val HyperCyanLight = Color(0xFF38BDF8)

// Light Surface Tokens
val LightBackground = Color(0xFFF4F6FA)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE9EEF5)
val LightOutline = Color(0xFFDCE3EE)
val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF526075)

// Dark Surface Tokens
val DarkBackground = Color(0xFF080B12)
val DarkSurface = Color(0xFF111622)
val DarkSurfaceVariant = Color(0xFF1A2233)
val DarkOutline = Color(0xFF263044)
val DarkTextPrimary = Color(0xFFF8FAFC)
val DarkTextSecondary = Color(0xFF94A3B8)

// Semantic Status Colors
val StatusEmerald = Color(0xFF10B981)
val StatusAmber = Color(0xFFF59E0B)
val StatusCoral = Color(0xFFEF4444)

// Curated Swatch Palettes for Clock Text & Background
object ClockColorPalettes {
    val textColors: List<Long> = listOf(
        0xFFFFFFFF, // Pure White
        0xFF0F172A, // Deep Ink
        0xFF38BDF8, // Hyper Cyan
        0xFF60A5FA, // Sky Blue
        0xFF34D399, // Mint Emerald
        0xFFFBBF24, // Solar Amber
        0xFFFB7185, // Coral Rose
        0xFFC084FC  // Soft Violet
    )

    val backgroundColors: List<Long> = listOf(
        0xFF0F172A, // Midnight Obsidian
        0xFF000000, // Pure AMOLED Black
        0xFFFFFFFF, // Frosted White
        0xFF0C2340, // Deep Cobalt
        0xFF0F2922, // Deep Emerald
        0xFF2A1429, // Plum Glass
        0xFF291B12, // Warm Espresso
        0xFF1E293B  // Cool Slate
    )
}
