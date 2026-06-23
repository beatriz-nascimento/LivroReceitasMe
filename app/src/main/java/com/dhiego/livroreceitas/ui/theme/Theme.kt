package com.dhiego.livroreceitas.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color.White,
    primaryContainer = PeachContainer,
    onPrimaryContainer = PeachOnContainer,
    secondary = Honey,
    onSecondary = Color.White,
    secondaryContainer = HoneyContainer,
    onSecondaryContainer = HoneyOnContainer,
    tertiary = Sage,
    onTertiary = Color.White,
    tertiaryContainer = SageContainer,
    onTertiaryContainer = SageOnContainer,
    background = Cream,
    onBackground = CreamOn,
    surface = Cream,
    onSurface = CreamOn,
    surfaceVariant = CreamVariant,
    onSurfaceVariant = CreamVariantOn,
    outline = WarmOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaLight,
    onPrimary = OnTerracottaDark,
    primaryContainer = TerracottaDarkContainer,
    onPrimaryContainer = TerracottaDarkOnContainer,
    secondary = HoneyLight,
    onSecondary = OnHoneyDark,
    secondaryContainer = HoneyDarkContainer,
    onSecondaryContainer = HoneyDarkOnContainer,
    tertiary = SageLight,
    onTertiary = OnSageDark,
    tertiaryContainer = SageDarkContainer,
    onTertiaryContainer = SageDarkOnContainer,
    background = DarkBg,
    onBackground = DarkOn,
    surface = DarkBg,
    onSurface = DarkOn,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkSurfaceVariantOn,
    outline = DarkOutline
)

@Composable
fun LivroReceitasMãeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Custom brand colors (no wallpaper-based dynamic color) for a consistent look.
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
