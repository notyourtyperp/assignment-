package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Palette Tokens (Stitch Light HTML)
val LightPrimary = Color(0xFF3525CD)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFF4F46E5)
val LightOnPrimaryContainer = Color(0xFFDAD7FF)
val LightPrimaryFixed = Color(0xFFE2DFFF)
val LightOnPrimaryFixed = Color(0xFF0F0069)
val LightOnPrimaryFixedVariant = Color(0xFF3323CC)

val LightSecondary = Color(0xFF006C49)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFF6CF8BB)
val LightOnSecondaryContainer = Color(0xFF00714D)
val LightSecondaryFixed = Color(0xFF6FFBBE)
val LightOnSecondaryFixed = Color(0xFF002113)

val LightTertiary = Color(0xFF95002B)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFBF0F3C)
val LightOnTertiaryContainer = Color(0xFFFFD0D2)
val LightTertiaryFixed = Color(0xFFFFDADB)
val LightOnTertiaryFixed = Color(0xFF40000D)
val LightOnTertiaryFixedVariant = Color(0xFF92002A)

val LightError = Color(0xFFBA1A1A)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFFDAD6)
val LightOnErrorContainer = Color(0xFF93000A)

val LightSurface = Color(0xFFFAF8FF)
val LightOnSurface = Color(0xFF131B2E)
val LightOnSurfaceVariant = Color(0xFF464555)
val LightSurfaceVariant = Color(0xFFDAE2FD)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFF2F3FF)
val LightSurfaceContainer = Color(0xFFEAEDFF)
val LightSurfaceContainerHigh = Color(0xFFE2E7FF)
val LightSurfaceContainerHighest = Color(0xFFDAE2FD)
val LightOutline = Color(0xFF777587)
val LightOutlineVariant = Color(0xFFC7C4D8)
val LightInverseSurface = Color(0xFF283044)
val LightInverseOnSurface = Color(0xFFEEF0FF)

// Dark Palette Tokens (Stitch Dark HTML)
val DarkPrimary = Color(0xFFC0C1FF)
val DarkOnPrimary = Color(0xFF1000A9)
val DarkPrimaryContainer = Color(0xFF8083FF)
val DarkPrimaryContainerVibrant = Color(0xFF6366F1)
val DarkOnPrimaryContainer = Color(0xFF0D0096)
val DarkPrimaryFixed = Color(0xFFE1E0FF)
val DarkOnPrimaryFixed = Color(0xFF07006C)
val DarkOnPrimaryFixedVariant = Color(0xFF2F2EBE)

val DarkSecondary = Color(0xFF4EDEA3)
val DarkOnSecondary = Color(0xFF003824)
val DarkSecondaryContainer = Color(0xFF00A572)
val DarkOnSecondaryContainer = Color(0xFF00311F)
val DarkSecondaryFixed = Color(0xFF6FFBBE)
val DarkOnSecondaryFixed = Color(0xFF002113)

val DarkTertiary = Color(0xFFFFB2B7)
val DarkOnTertiary = Color(0xFF67001B)
val DarkTertiaryContainer = Color(0xFFFF516A)
val DarkOnTertiaryContainer = Color(0xFF5B0017)
val DarkTertiaryFixed = Color(0xFFFFDADB)
val DarkOnTertiaryFixed = Color(0xFF40000D)
val DarkOnTertiaryFixedVariant = Color(0xFF92002A)

val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)
val DarkErrorContainer = Color(0xFF93000A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)

val DarkSurface = Color(0xFF0C1322)
val DarkSurfaceDeep = Color(0xFF0B0F19)
val DarkOnSurface = Color(0xFFDCE2F7)
val DarkOnSurfaceVariant = Color(0xFFC7C4D7)
val DarkSurfaceVariant = Color(0xFF2E3545)
val DarkSurfaceContainerLowest = Color(0xFF070E1D)
val DarkSurfaceContainerLow = Color(0xFF141B2B)
val DarkSurfaceContainer = Color(0xFF191F2F)
val DarkSurfaceContainerHigh = Color(0xFF232A3A)
val DarkSurfaceContainerHighest = Color(0xFF2E3545)
val DarkOutline = Color(0xFF908FA0)
val DarkOutlineVariant = Color(0xFF464554)
val DarkInverseSurface = Color(0xFFDCE2F7)
val DarkInverseOnSurface = Color(0xFF293040)

// Shared Accent Tokens
val Amber500 = Color(0xFFF59E0B)
val Amber600 = Color(0xFFD97706)
val AmberOrange = Color(0xFFE65100)
val Rose500 = Color(0xFFF43F5E)
val Rose600 = Color(0xFFE11D48)
val Pink500 = Color(0xFFEC4899)
val Pink600 = Color(0xFFDB2777)
val Emerald500 = Color(0xFF10B981)
val Teal600 = Color(0xFF0D9488)

@Immutable
data class SplitTreatColors(
    val isDark: Boolean,
    val primaryFixed: Color,
    val onPrimaryFixed: Color,
    val onPrimaryFixedVariant: Color,
    val secondaryFixed: Color,
    val onSecondaryFixed: Color,
    val tertiaryFixed: Color,
    val onTertiaryFixed: Color,
    val onTertiaryFixedVariant: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val mutedText: Color,
    val donutFood: Color,
    val donutRent: Color,
    val donutFun: Color,
    val donutCommute: Color,
    val positiveGreen: Color,
    val positiveGreenBg: Color,
    val positiveGreenText: Color,
    val partyAmber: Color,
    val partyPink: Color,
    val partyRose: Color,
)

val LightSplitTreatColors = SplitTreatColors(
    isDark = false,
    primaryFixed = LightPrimaryFixed,
    onPrimaryFixed = LightOnPrimaryFixed,
    onPrimaryFixedVariant = LightOnPrimaryFixedVariant,
    secondaryFixed = LightSecondaryFixed,
    onSecondaryFixed = LightOnSecondaryFixed,
    tertiaryFixed = LightTertiaryFixed,
    onTertiaryFixed = LightOnTertiaryFixed,
    onTertiaryFixedVariant = LightOnTertiaryFixedVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    cardSurface = LightSurfaceContainerLowest,
    cardBorder = Color(0xFFE5E7F5),
    mutedText = LightOnSurfaceVariant,
    donutFood = Color(0xFF4F46E5),
    donutRent = Color(0xFF006C49),
    donutFun = Color(0xFFBF0F3C),
    donutCommute = Color(0xFFE65100),
    positiveGreen = LightSecondary,
    positiveGreenBg = LightSecondaryContainer.copy(alpha = 0.45f),
    positiveGreenText = LightOnSecondaryContainer,
    partyAmber = Amber500,
    partyPink = Pink500,
    partyRose = Rose500,
)

val DarkSplitTreatColors = SplitTreatColors(
    isDark = true,
    primaryFixed = DarkPrimaryFixed,
    onPrimaryFixed = DarkOnPrimaryFixed,
    onPrimaryFixedVariant = DarkOnPrimaryFixedVariant,
    secondaryFixed = DarkSecondaryFixed,
    onSecondaryFixed = DarkOnSecondaryFixed,
    tertiaryFixed = DarkTertiaryFixed,
    onTertiaryFixed = DarkOnTertiaryFixed,
    onTertiaryFixedVariant = DarkOnTertiaryFixedVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    cardSurface = Color(0xFF141B2B),
    cardBorder = Color(0xFF2B3447),
    mutedText = Color(0xFF9CA3AF),
    donutFood = Color(0xFF8083FF),
    donutRent = Color(0xFF4EDEA3),
    donutFun = Color(0xFFFF516A),
    donutCommute = Color(0xFFF59E0B),
    positiveGreen = DarkSecondary,
    positiveGreenBg = Color(0xFF005236).copy(alpha = 0.75f),
    positiveGreenText = DarkSecondary,
    partyAmber = Amber500,
    partyPink = Pink500,
    partyRose = Rose500,
)

val LocalSplitTreatColors = staticCompositionLocalOf { LightSplitTreatColors }
