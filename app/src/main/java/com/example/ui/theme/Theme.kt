package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val UniorgexDarkColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = DeepBlack,
    primaryContainer = DarkGray,
    onPrimaryContainer = PureWhite,
    secondary = LightGray,
    onSecondary = DeepBlack,
    secondaryContainer = Anthracite,
    onSecondaryContainer = LightGray,
    tertiary = MutedSilver,
    onTertiary = DeepBlack,
    background = DeepBlack,
    onBackground = PureWhite,
    surface = Anthracite,
    onSurface = PureWhite,
    surfaceVariant = DarkGray,
    onSurfaceVariant = MutedSilver,
    outline = SlateBorderDark,
    outlineVariant = DarkGray,
    error = StatusError,
    onError = PureWhite
)

private val UniorgexLightColorScheme = lightColorScheme(
    primary = DeepBlack,
    onPrimary = PureWhite,
    primaryContainer = LightGray,
    onPrimaryContainer = DeepBlack,
    secondary = DarkGray,
    onSecondary = PureWhite,
    secondaryContainer = OffWhite,
    onSecondaryContainer = DeepBlack,
    tertiary = MediumGray,
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = DeepBlack,
    surface = OffWhite,
    onSurface = DeepBlack,
    surfaceVariant = LightGray,
    onSurfaceVariant = MediumGray,
    outline = LightGray,
    outlineVariant = OffWhite,
    error = StatusError,
    onError = PureWhite
)

val UniorgexShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

@Composable
fun UniorgexTheme(
    themeMode: String = "dark",
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode.lowercase()) {
        "light" -> false
        "system" -> isSystemInDarkTheme()
        else -> true
    }

    MaterialTheme(
        colorScheme = if (useDark) UniorgexDarkColorScheme else UniorgexLightColorScheme,
        typography = UniorgexTypography,
        shapes = UniorgexShapes,
        content = content
    )
}
