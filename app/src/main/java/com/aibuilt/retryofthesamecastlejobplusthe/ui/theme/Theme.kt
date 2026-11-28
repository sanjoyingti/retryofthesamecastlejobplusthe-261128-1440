package com.aibuilt.retryofthesamecastlejobplusthe.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF2F4B8F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD9E2FF),
    onPrimaryContainer = Color(0xFF001945),
    secondary = Color(0xFF6F5B3E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF3E0C4),
    onSecondaryContainer = Color(0xFF271904),
    tertiary = Color(0xFF2E6B4F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFB1F0CE),
    onTertiaryContainer = Color(0xFF002114),
    background = Color(0xFFFDFBFF),
    onBackground = Color(0xFF1B1B1F),
    surface = Color(0xFFFDFBFF),
    onSurface = Color(0xFF1B1B1F),
    surfaceVariant = Color(0xFFE2E2EC),
    onSurfaceVariant = Color(0xFF45464F),
    outline = Color(0xFF757780),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB0C6FF),
    onPrimary = Color(0xFF002E6A),
    primaryContainer = Color(0xFF17356F),
    onPrimaryContainer = Color(0xFFD9E2FF),
    secondary = Color(0xFFDCC49B),
    onSecondary = Color(0xFF3D2E12),
    secondaryContainer = Color(0xFF564428),
    onSecondaryContainer = Color(0xFFF3E0C4),
    tertiary = Color(0xFF9AD3B2),
    onTertiary = Color(0xFF003825),
    tertiaryContainer = Color(0xFF16513A),
    onTertiaryContainer = Color(0xFFB1F0CE),
    background = Color(0xFF1B1B1F),
    onBackground = Color(0xFFE3E1E6),
    surface = Color(0xFF1B1B1F),
    onSurface = Color(0xFFE3E1E6),
    surfaceVariant = Color(0xFF45464F),
    onSurfaceVariant = Color(0xFFC5C6D0),
    outline = Color(0xFF8F909A),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun CastleJobsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        content = content
    )
}
