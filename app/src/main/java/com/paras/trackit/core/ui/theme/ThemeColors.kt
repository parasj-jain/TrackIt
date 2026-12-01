package com.paras.trackit.core.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// -----------------------------------------------------------------------------
// Base Brand Colors
// -----------------------------------------------------------------------------
val TrackItYellow = Color(0xFFEAF26A)
val TrackItEmerald = Color(0xFF00D492)
val TrackItNavy = Color(0xFF0A1535)
val TrackItStale = Color(0xFF020618)
val TrackItSurfaceDark = Color(0xFF16244D)
val TrackItSurfaceVariantDark = Color(0xFF22315E)

val IncomeGreen = Color(0xFF42D27A)
val ExpenseRed = Color(0xFFFF6B6B)

// -----------------------------------------------------------------------------
// Light Theme Color Scheme
// -----------------------------------------------------------------------------
val TrackItLightColorScheme = lightColorScheme(
    primary = Color(0xFF00895B), // Accessible rich emerald for light backgrounds
    onPrimary = Color(0xFFFFFFFF),

    primaryContainer = Color(0xFFD1FAE5), // Soft mint green container
    onPrimaryContainer = Color(0xFF064E3B), // Deep emerald text

    secondary = Color(0xFF0284C7), // Sky blue 600
    onSecondary = Color(0xFFFFFFFF),

    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0369A1),

    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),

    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),

    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF64748B),

    outline = Color(0xFFCBD5E1),

    error = Color(0xFFDC2626), // Accessible Red 600 for light theme
    onError = Color(0xFFFFFFFF)
)

// -----------------------------------------------------------------------------
// Dark Theme Color Scheme (Matching TrackIt Website Landing Page)
// -----------------------------------------------------------------------------
val TrackItDarkColorScheme = darkColorScheme(
    primary = TrackItEmerald, // #00D492 Vibrant Mint Emerald
    onPrimary = TrackItStale, // #020618 Dark text on primary buttons

    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Color(0xFFA7F3D0),

    secondary = Color(0xFF38BDF8),
    onSecondary = TrackItStale,

    secondaryContainer = Color(0xFF0369A1),
    onSecondaryContainer = Color(0xFFE0F2FE),

    background = TrackItStale, // #020618 Deep Stale Dark Background
    onBackground = Color(0xFFFFFFFF),

    surface = TrackItNavy, // #0A1535 Deep Navy Surface Cards
    onSurface = Color(0xFFFFFFFF),

    surfaceVariant = TrackItSurfaceDark, // #16244D Surface Variant
    onSurfaceVariant = Color(0xFF94A3B8), // Slate 400 for secondary text

    outline = Color(0xFF334155),

    error = ExpenseRed,
    onError = TrackItStale
)
