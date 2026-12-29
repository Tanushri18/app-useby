package io.github.tanushri18.useby.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// How the shelf look maps to Material roles:
// primaryContainer = shelf wall, tertiary = shelf board,
// secondary = "use soon" ticket.

/** The "use now" ticket. Kept apart from error, which must stay readable as text in dark mode. */
val TicketRed = Color(0xFFC4321F)

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F5A3A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1F5A3A),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFFFD34D),
    onSecondary = Color(0xFF2B2100),
    secondaryContainer = Color(0xFFDCE8DD),
    onSecondaryContainer = Color(0xFF15291E),
    tertiary = Color(0xFFE3A72F),
    onTertiary = Color(0xFF2B2100),
    error = Color(0xFFC4321F),
    onError = Color.White,
    background = Color(0xFFEFF4EE),
    onBackground = Color(0xFF15291E),
    surface = Color(0xFFEFF4EE),
    onSurface = Color(0xFF15291E),
    onSurfaceVariant = Color(0xFF4C6154),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFDCE8DD),
    inverseSurface = Color(0xFF15291E),
    inverseOnSurface = Color(0xFFEFF4EE),
    inversePrimary = Color(0xFF95D5A0),
    outline = Color(0xFF6D8175),
    outlineVariant = Color(0xFFD3DED4),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF95D5A0),
    onPrimary = Color(0xFF0B2A18),
    primaryContainer = Color(0xFF17412B),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFFFD34D),
    onSecondary = Color(0xFF2B2100),
    secondaryContainer = Color(0xFF24382B),
    onSecondaryContainer = Color(0xFFE8F1EA),
    tertiary = Color(0xFFC98F22),
    onTertiary = Color(0xFF2B2100),
    error = Color(0xFFFFB4A6),
    onError = Color(0xFF5F1409),
    background = Color(0xFF0F1A14),
    onBackground = Color(0xFFE8F1EA),
    surface = Color(0xFF0F1A14),
    onSurface = Color(0xFFE8F1EA),
    onSurfaceVariant = Color(0xFFA9BBAE),
    surfaceContainerLowest = Color(0xFF0B140F),
    surfaceContainerLow = Color(0xFF16231B),
    surfaceContainer = Color(0xFF1B2A21),
    surfaceContainerHigh = Color(0xFF213329),
    surfaceContainerHighest = Color(0xFF2C3F33),
    inverseSurface = Color(0xFFE8F1EA),
    inverseOnSurface = Color(0xFF15291E),
    inversePrimary = Color(0xFF1F5A3A),
    outline = Color(0xFF87998D),
    outlineVariant = Color(0xFF2C3F33),
)

@Composable
fun UseByTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = UseByTypography,
        content = content,
    )
}
