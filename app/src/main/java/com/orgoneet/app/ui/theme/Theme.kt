package com.orgoneet.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = OrgoTeal,
    onPrimary = Color.White,
    primaryContainer = OrgoMintSurface,
    onPrimaryContainer = OrgoTealDark,
    secondary = OrgoAmber,
    onSecondary = Color.White,
    secondaryContainer = OrgoAmberBg,
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = OrgoIndigo,
    onTertiary = Color.White,
    tertiaryContainer = OrgoIndigoBg,
    onTertiaryContainer = OrgoIndigo,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    outline = LightOutline,
    error = OrgoCoral,
    onError = Color.White,
    errorContainer = OrgoCoralBg,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColors = darkColorScheme(
    primary = OrgoTealLight,
    onPrimary = Color(0xFF042F25),
    primaryContainer = Color(0xFF0E3E33),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF451A03),
    secondaryContainer = OrgoAmberDarkBg,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = AdminSlateAccent,
    onTertiary = Color(0xFF082F49),
    tertiaryContainer = Color(0xFF1E3A5F),
    onTertiaryContainer = Color(0xFFBAE6FD),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = DarkOutline,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF4C1414),
    onErrorContainer = Color(0xFFFECACA)
)

private val OrgoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun OrgoNEETTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = OrgoTypography,
        shapes = OrgoShapes,
        content = content
    )
}
