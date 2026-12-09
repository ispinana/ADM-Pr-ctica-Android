package edu.ucam.mangateka.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Claro = lightColorScheme(
    primary = Color(0xFF9B3548),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD9),
    onPrimaryContainer = Color(0xFF561522),
    secondary = Color(0xFF76504D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF4E2DB),
    onSecondaryContainer = Color(0xFF482A29),
    tertiary = Color(0xFF4B6269),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFDCEAED),
    onTertiaryContainer = Color(0xFF253D45),
    background = Color(0xFFFAF5EF),
    onBackground = TintaEditorial,
    surface = Color(0xFFFFFCF8),
    onSurface = TintaEditorial,
    surfaceVariant = Color(0xFFEDE1DD),
    onSurfaceVariant = Color(0xFF665657),
    outline = Color(0xFF857474),
    outlineVariant = Color(0xFFE0D1CB),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFBF2ED),
    surfaceContainer = Color(0xFFF5EBE5),
    surfaceContainerHigh = Color(0xFFEFE5DF),
    surfaceContainerHighest = Color(0xFFE9DED8)
)

private val Oscuro = darkColorScheme(
    primary = Color(0xFFFFB3BC),
    onPrimary = Color(0xFF601627),
    primaryContainer = Color(0xFF6D2939),
    onPrimaryContainer = Color(0xFFFFDADD),
    secondary = Color(0xFFEDBEB7),
    onSecondary = Color(0xFF462926),
    secondaryContainer = Color(0xFF513632),
    onSecondaryContainer = Color(0xFFFFDAD4),
    tertiary = Color(0xFFAFCDD6),
    onTertiary = Color(0xFF253D45),
    tertiaryContainer = Color(0xFF354D54),
    onTertiaryContainer = Color(0xFFD4EAF1),
    background = Color(0xFF181318),
    onBackground = Color(0xFFF5E7E6),
    surface = Color(0xFF221B22),
    onSurface = Color(0xFFF5E7E6),
    surfaceVariant = Color(0xFF493A43),
    onSurfaceVariant = Color(0xFFD7C3C8),
    outline = Color(0xFFA38E96),
    outlineVariant = Color(0xFF55454D),
    surfaceContainerLowest = Color(0xFF161116),
    surfaceContainerLow = Color(0xFF261E26),
    surfaceContainer = Color(0xFF2C232C),
    surfaceContainerHigh = Color(0xFF372D36),
    surfaceContainerHighest = Color(0xFF423740)
)

private val Formas = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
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