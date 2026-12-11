package edu.ucam.mangateka.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Claro = lightColorScheme(
    primary = RojoEditorial,
    onPrimary = PapelEditorial,
    primaryContainer = RojoEditorial,
    onPrimaryContainer = PapelEditorial,
    secondary = Color(0xFF505050),
    onSecondary = PapelEditorial,
    secondaryContainer = Color(0xFFEDEDED),
    onSecondaryContainer = TintaEditorial,
    tertiary = Color(0xFF484848),
    onTertiary = PapelEditorial,
    tertiaryContainer = Color(0xFFF0F0F0),
    onTertiaryContainer = TintaEditorial,
    background = Color(0xFFF7F7F7),
    onBackground = TintaEditorial,
    surface = PapelEditorial,
    onSurface = TintaEditorial,
    surfaceVariant = Color(0xFFECECEC),
    onSurfaceVariant = Color(0xFF4F4F4F),
    outline = Color(0xFF727272),
    outlineVariant = Color(0xFFD4D4D4),
    surfaceTint = Color(0xFF444444),
    surfaceContainerLowest = PapelEditorial,
    surfaceContainerLow = Color(0xFFF7F7F7),
    surfaceContainer = Color(0xFFF0F0F0),
    surfaceContainerHigh = Color(0xFFE8E8E8),
    surfaceContainerHighest = Color(0xFFDCDCDC)
)

private val Oscuro = darkColorScheme(
    primary = RojoSobreNegro,
    onPrimary = TintaEditorial,
    primaryContainer = RojoEditorial,
    onPrimaryContainer = PapelEditorial,
    secondary = Color(0xFFCDCDCD),
    onSecondary = TintaEditorial,
    secondaryContainer = Color(0xFF303030),
    onSecondaryContainer = PapelEditorial,
    tertiary = Color(0xFFD0D0D0),
    onTertiary = TintaEditorial,
    tertiaryContainer = Color(0xFF292929),
    onTertiaryContainer = PapelEditorial,
    background = TintaEditorial,
    onBackground = PapelEditorial,
    surface = Color(0xFF1F1F1F),
    onSurface = PapelEditorial,
    surfaceVariant = Color(0xFF333333),
    onSurfaceVariant = Color(0xFFC9C9C9),
    outline = Color(0xFF969696),
    outlineVariant = Color(0xFF4B4B4B),
    surfaceTint = Color(0xFFBDBDBD),
    surfaceContainerLowest = Color(0xFF111111),
    surfaceContainerLow = Color(0xFF1B1B1B),
    surfaceContainer = Color(0xFF242424),
    surfaceContainerHigh = Color(0xFF2E2E2E),
    surfaceContainerHighest = Color(0xFF383838)
)

private val Formas = Shapes(
    small = CutCornerShape(topEnd = 2.dp),
    medium = CutCornerShape(topEnd = 4.dp, bottomStart = 2.dp),
    large = CutCornerShape(topEnd = 7.dp, bottomStart = 3.dp),
    extraLarge = CutCornerShape(topEnd = 12.dp, bottomStart = 5.dp)
)

@Composable
fun MangatekaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) Oscuro else Claro,
        typography = Tipografia,
        shapes = Formas,
        content = content
    )
}