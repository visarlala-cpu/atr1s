package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.AppThemeStyle

private val DarkColorScheme = darkColorScheme(
    primary = IndigoPrimaryDark,
    onPrimary = IndigoOnPrimaryContainer,
    primaryContainer = IndigoPrimaryContainerDark,
    onPrimaryContainer = IndigoPrimaryContainer,
    secondary = AmberSecondaryDark,
    onSecondary = AmberOnSecondaryContainer,
    secondaryContainer = AmberSecondaryContainerDark,
    onSecondaryContainer = AmberSecondaryContainer,
    tertiary = EmeraldTertiaryDark,
    onTertiary = EmeraldOnTertiaryContainer,
    tertiaryContainer = EmeraldTertiaryContainerDark,
    onTertiaryContainer = EmeraldTertiaryContainer,
    error = CoralError,
    errorContainer = CoralErrorContainer,
    background = SurfaceBackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceCardDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark
)

private val SkyColorScheme = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = IndigoPrimaryContainer,
    onPrimaryContainer = IndigoOnPrimaryContainer,
    secondary = AmberSecondary,
    onSecondary = Color.White,
    secondaryContainer = AmberSecondaryContainer,
    onSecondaryContainer = AmberOnSecondaryContainer,
    tertiary = EmeraldTertiary,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldTertiaryContainer,
    onTertiaryContainer = EmeraldOnTertiaryContainer,
    error = CoralError,
    onError = Color.White,
    errorContainer = CoralErrorContainer,
    onErrorContainer = Color(0xFF881337),
    background = SurfaceBackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceCardLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight
)

private val ForestColorScheme = lightColorScheme(
    primary = Color(0xFF059669),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = Color(0xFFD97706),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = Color(0xFF0284C7),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF0C4A6E),
    error = CoralError,
    onError = Color.White,
    errorContainer = CoralErrorContainer,
    onErrorContainer = Color(0xFF881337),
    background = Color(0xFFF2FBF7),
    onBackground = Color(0xFF062E24),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF062E24),
    surfaceVariant = Color(0xFFE6F4EE),
    onSurfaceVariant = Color(0xFF335C50),
    outline = Color(0xFFC6E6D8)
)

private val SunsetColorScheme = lightColorScheme(
    primary = Color(0xFFEA580C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFEDD5),
    onPrimaryContainer = Color(0xFF7C2D12),
    secondary = Color(0xFFDB2777),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE7F3),
    onSecondaryContainer = Color(0xFF831843),
    tertiary = Color(0xFF7C3AED),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDE9FE),
    onTertiaryContainer = Color(0xFF4C1D95),
    error = CoralError,
    onError = Color.White,
    errorContainer = CoralErrorContainer,
    onErrorContainer = Color(0xFF881337),
    background = Color(0xFFFFF8F3),
    onBackground = Color(0xFF2D160B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2D160B),
    surfaceVariant = Color(0xFFFEECE2),
    onSurfaceVariant = Color(0xFF6B4232),
    outline = Color(0xFFF5D0BE)
)

val KuizeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun KuizeKlasa4Theme(
    themeStyle: AppThemeStyle = AppThemeStyle.SKY,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val useDark = themeStyle.isDark
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        themeStyle == AppThemeStyle.NIGHT -> DarkColorScheme
        themeStyle == AppThemeStyle.FOREST -> ForestColorScheme
        themeStyle == AppThemeStyle.SUNSET -> SunsetColorScheme
        else -> SkyColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KuizeTypography,
        shapes = KuizeShapes,
        content = content
    )
}
