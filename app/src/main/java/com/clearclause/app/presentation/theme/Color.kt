package com.clearclause.app.presentation.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

val ObsidianBackground = Color(0xFF090D16)
val GlassSurfaceDark = Color(0xFF121826)
val GlassSurfaceVariant = Color(0xFF1A2336)
val GlassBorder = Color(0x26FFFFFF)

val CyberIndigo = Color(0xFF6366F1)
val CyberCyan = Color(0xFF06B6D4)
val EmeraldSafe = Color(0xFF10B981)
val EmeraldGlow = Color(0xFF34D399)
val AmberWarn = Color(0xFFF59E0B)
val CrimsonTrap = Color(0xFFF43F5E)
val CrimsonBright = Color(0xFFFB7185)

val DarkGlassColors = darkColorScheme(
    primary = CyberIndigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E1E38),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = CyberCyan,
    onSecondary = Color(0xFF083344),
    secondaryContainer = Color(0xFF164E63),
    onSecondaryContainer = Color(0xFFCFFAFE),
    background = ObsidianBackground,
    onBackground = Color(0xFFF8FAFC),
    surface = GlassSurfaceDark,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = GlassSurfaceVariant,
    onSurfaceVariant = Color(0xFF94A3B8),
    error = CrimsonTrap
)
