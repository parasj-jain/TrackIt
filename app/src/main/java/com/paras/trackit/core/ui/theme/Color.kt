package com.paras.trackit.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

// ---------------- LIGHT THEME ----------------
val Primary = Color(0xFF69AEA9)
val OnPrimary = Color(0xFFFFFFFF)
val PrimaryContainer = Color(0xFFCFE8E5)
val OnPrimaryContainer = Color(0xFF0F3F3C)

val Secondary = Color(0xFF7A9E9B)
val OnSecondary = Color(0xFFFFFFFF)
val SecondaryContainer = Color(0xFFDDEDEC)
val OnSecondaryContainer = Color(0xFF102F2D)

val Background = Color(0xFFF7FAF9)
val OnBackground = Color(0xFF1A1C1C)

val Surface = Color(0xFFFFFFFF)
val OnSurface = Color(0xFF1A1C1C)

val SurfaceVariant = Color(0xFFE1ECEA)
val OnSurfaceVariant = Color(0xFF404947)

val Outline = Color(0xFFC5D1CF)

// Status Colors
val Success = Color(0xFF4CAF50)
val Error = Color(0xFFE53935)
val Warning = Color(0xFFFB8C00)
val Info = Color(0xFF2196F3)

// ---------------- DARK THEME ----------------
val PrimaryDark = Color(0xFF69AEA9)
val OnPrimaryDark = Color(0xFF003735)
val PrimaryContainerDark = Color(0xFF2F6F6B)
val OnPrimaryContainerDark = Color(0xFFCFE8E5)

val SecondaryDark = Color(0xFF9EC4C1)
val OnSecondaryDark = Color(0xFF003735)
val SecondaryContainerDark = Color(0xFF2C4F4C)
val OnSecondaryContainerDark = Color(0xFFDDEDEC)

val BackgroundDark = Color(0xFF121414)
val OnBackgroundDark = Color(0xFFE6E9E8)

val SurfaceDark = Color(0xFF1B1F1E)
val OnSurfaceDark = Color(0xFFE6E9E8)

val SurfaceVariantDark = Color(0xFF404947)
val OnSurfaceVariantDark = Color(0xFFC0C9C7)

val OutlineDark = Color(0xFF3A4442)

// Status (Dark)
val SuccessDark = Color(0xFF66BB6A)
val ErrorDark = Color(0xFFEF5350)
val WarningDark = Color(0xFFFFA726)
val InfoDark = Color(0xFF42A5F5)



val ColorScheme.success: Color get() = Success
val ColorScheme.warning: Color get() = Warning