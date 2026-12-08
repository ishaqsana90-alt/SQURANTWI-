package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class SQuranColors(
    val juzHeaderBackground: Color,
    val juzHeaderText: Color,
    val divider: Color,
    val tabInactive: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val emerald: Color,
    val emeraldContainer: Color,
    val gold: Color,
    val goldContainer: Color
)

private val LightExtraColors = SQuranColors(
    juzHeaderBackground = JuzHeaderGray,
    juzHeaderText = JuzHeaderText,
    divider = QuranDivider,
    tabInactive = QuranTabInactive,
    textPrimary = QuranTextPrimary,
    textSecondary = QuranTextSecondary,
    emerald = IslamicEmerald,
    emeraldContainer = IslamicEmeraldContainer,
    gold = IslamicGold,
    goldContainer = IslamicGoldContainer
)

private val DarkExtraColors = SQuranColors(
    juzHeaderBackground = DarkJuzHeader,
    juzHeaderText = DarkTextPrimary,
    divider = DarkDivider,
    tabInactive = DarkTextSecondary,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    emerald = Color(0xFF34D399),
    emeraldContainer = Color(0xFF064E3B),
    gold = Color(0xFFFBBF24),
    goldContainer = Color(0xFF422006)
)

val LocalSQuranColors = staticCompositionLocalOf { LightExtraColors }

private val LightColorScheme = lightColorScheme(
    primary = QuranBlue,
    onPrimary = Color.White,
    primaryContainer = QuranBlueContainer,
    onPrimaryContainer = QuranDeepBlue,
    secondary = IslamicEmerald,
    onSecondary = Color.White,
    secondaryContainer = IslamicEmeraldContainer,
    onSecondaryContainer = IslamicEmerald,
    tertiary = IslamicGold,
    onTertiary = Color.White,
    tertiaryContainer = IslamicGoldContainer,
    onTertiaryContainer = Color(0xFF5C4304),
    background = QuranWhite,
    onBackground = QuranTextPrimary,
    surface = QuranWhite,
    onSurface = QuranTextPrimary,
    surfaceVariant = QuranSurfaceSubtle,
    onSurfaceVariant = QuranTextSecondary,
    outline = QuranDivider,
    error = ErrorRed,
    errorContainer = ErrorRedContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkBlueAccent,
    onPrimary = Color(0xFF0B2545),
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF34D399),
    onSecondary = Color(0xFF022C22),
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF422006),
    background = DarkBg,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = Color(0xFF273449),
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkDivider
)

@Composable
fun SQuranTwiTheme(
    darkTheme: Boolean = false, // Light clean Quran white default matching reference screenshot
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    CompositionLocalProvider(LocalSQuranColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SQuranTypography,
            content = content
        )
    }
}
