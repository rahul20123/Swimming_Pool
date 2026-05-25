package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Natural Tones Color Configurations
private val DarkNaturalColorScheme = darkColorScheme(
    primary = Color(0xFF80D4D4),
    secondary = Color(0xFF4A6363),
    tertiary = Color(0xFF4C627B),
    background = NaturalDarkBg,
    surface = Color(0xFF191C1C),
    onPrimary = Color(0xFF003737),
    onSecondary = Color.White,
    onBackground = Color(0xFFE0E3E3),
    onSurface = Color(0xFFE0E3E3),
    surfaceVariant = Color(0xFF3F4948),
    onSurfaceVariant = Color(0xFFBEC8C8),
    outline = Color(0xFF899393)
)

private val LightNaturalColorScheme = lightColorScheme(
    primary = NaturalPrimary,
    secondary = NaturalSecondary,
    tertiary = NaturalTertiary,
    background = NaturalLightBg,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color(0xFF003737),
    onBackground = NaturalTextDark,
    onSurface = NaturalTextDark,
    surfaceVariant = NaturalSurfaceVariant,
    onSurfaceVariant = NaturalTextMedium,
    outline = NaturalBorder
)

// Teal Splash Color Configurations
private val DarkTealColorScheme = darkColorScheme(
    primary = TealPrimary,
    secondary = TealSecondary,
    tertiary = TealTertiary,
    background = TealDarkBg,
    surface = Color(0xFF16252E),
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = TextLight,
    onSurface = TextLight,
    surfaceVariant = Color(0xFF1F3542)
)

private val LightTealColorScheme = lightColorScheme(
    primary = TealPrimary,
    secondary = TealSecondary,
    tertiary = TealTertiary,
    background = TealLightBg,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = TextDark,
    onSurface = TextDark,
    surfaceVariant = Color(0xFFE0F2F1)
)

// Deep Ocean Color Configurations
private val DarkOceanColorScheme = darkColorScheme(
    primary = OceanPrimary,
    secondary = OceanSecondary,
    tertiary = OceanTertiary,
    background = OceanDarkBg,
    surface = Color(0xFF111726),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextLight,
    onSurface = TextLight,
    surfaceVariant = Color(0xFF1A223B)
)

private val LightOceanColorScheme = lightColorScheme(
    primary = OceanPrimary,
    secondary = OceanSecondary,
    tertiary = OceanTertiary,
    background = OceanLightBg,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextDark,
    onSurface = TextDark,
    surfaceVariant = Color(0xFFE8EBFD)
)

// Coral Lagoon Color Configurations
private val DarkCoralColorScheme = darkColorScheme(
    primary = CoralPrimary,
    secondary = CoralSecondary,
    tertiary = CoralTertiary,
    background = CoralDarkBg,
    surface = Color(0xFF281C15),
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = TextLight,
    onSurface = TextLight,
    surfaceVariant = Color(0xFF38271C)
)

private val LightCoralColorScheme = lightColorScheme(
    primary = CoralPrimary,
    secondary = CoralSecondary,
    tertiary = CoralTertiary,
    background = CoralLightBg,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = TextDark,
    onSurface = TextDark,
    surfaceVariant = Color(0xFFFFF3E0)
)

// Emerald Wave Color Configurations
private val DarkEmeraldColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    secondary = EmeraldSecondary,
    tertiary = EmeraldTertiary,
    background = EmeraldDarkBg,
    surface = Color(0xFF0E221D),
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = TextLight,
    onSurface = TextLight,
    surfaceVariant = Color(0xFF143029)
)

private val LightEmeraldColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    secondary = EmeraldSecondary,
    tertiary = EmeraldTertiary,
    background = EmeraldLightBg,
    surface = Color.White,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = TextDark,
    onSurface = TextDark,
    surfaceVariant = Color(0xFFE0F7FA)
)

@Composable
fun PoolBookingTheme(
    accentName: String = "Natural Tones",
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when (accentName) {
        "Natural Tones" -> if (isDarkTheme) DarkNaturalColorScheme else LightNaturalColorScheme
        "Deep Ocean" -> if (isDarkTheme) DarkOceanColorScheme else LightOceanColorScheme
        "Coral Lagoon" -> if (isDarkTheme) DarkCoralColorScheme else LightCoralColorScheme
        "Emerald Wave" -> if (isDarkTheme) DarkEmeraldColorScheme else LightEmeraldColorScheme
        else -> if (isDarkTheme) DarkTealColorScheme else LightTealColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
