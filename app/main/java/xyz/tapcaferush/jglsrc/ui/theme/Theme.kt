package xyz.tapcaferush.jglsrc.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NavyColors = darkColorScheme(
    primary = Sky,
    onPrimary = Midnight,
    primaryContainer = HarborBlue,
    onPrimaryContainer = Ice,
    secondary = Periwinkle,
    onSecondary = Midnight,
    secondaryContainer = Color(0xFF313963),
    onSecondaryContainer = Color(0xFFE4E4FF),
    tertiary = Seafoam,
    onTertiary = Midnight,
    tertiaryContainer = Color(0xFF15434E),
    onTertiaryContainer = Color(0xFFB2F3ED),
    background = Navy,
    onBackground = Ice,
    surface = SlateBlue,
    onSurface = Ice,
    surfaceVariant = Color(0xFF304A66),
    onSurfaceVariant = Mist,
    surfaceContainerLowest = Midnight,
    surfaceContainerLow = Color(0xFF11253D),
    surfaceContainer = SlateBlue,
    surfaceContainerHigh = Color(0xFF1B344E),
    surfaceContainerHighest = Color(0xFF223B54),
    outline = Color(0xFF869DB8),
    outlineVariant = Color(0xFF506A84),
    error = Color(0xFFFFA9AB),
    onError = Color(0xFF4F1926),
    errorContainer = Color(0xFF582C40),
    onErrorContainer = Color(0xFFFFDCE0)
)

private val MidnightColors = NavyColors.copy(
    background = Midnight,
    surface = Navy,
    surfaceContainerLow = Color(0xFF0B1B2C),
    surfaceContainer = Navy,
    surfaceContainerHigh = Color(0xFF12273E),
    surfaceContainerHighest = SlateBlue
)

@Composable
fun TapCafeRushTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) MidnightColors else NavyColors,
        typography = Typography,
        content = content
    )
}
