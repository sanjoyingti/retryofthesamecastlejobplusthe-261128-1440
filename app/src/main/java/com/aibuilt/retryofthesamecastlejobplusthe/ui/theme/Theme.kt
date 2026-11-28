package com.aibuilt.retryofthesamecastlejobplusthe.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = Color(0xFF3F5369),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD7E4F5),
    onPrimaryContainer = Color(0xFF0F2233),
    secondary = Color(0xFF6B5B3E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF3E3C3),
    onSecondaryContainer = Color(0xFF251A05),
    background = Color(0xFFFBF8F3),
    onBackground = Color(0xFF1B1C1E),
    surface = Color(0xFFFBF8F3),
    onSurface = Color(0xFF1B1C1E),
    surfaceVariant = Color(0xFFE3E0DA),
    onSurfaceVariant = Color(0xFF46443F),
    outline = Color(0xFF77746E),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8C8EA),
    onPrimary = Color(0xFF0C2438),
    primaryContainer = Color(0xFF2A4157),
    onPrimaryContainer = Color(0xFFD7E4F5),
    secondary = Color(0xFFD8C49A),
    onSecondary = Color(0xFF3B2F13),
    secondaryContainer = Color(0xFF4F4225),
    onSecondaryContainer = Color(0xFFF3E3C3),
    background = Color(0xFF121416),
    onBackground = Color(0xFFE5E2DC),
    surface = Color(0xFF121416),
    onSurface = Color(0xFFE5E2DC),
    surfaceVariant = Color(0xFF44474A),
    onSurfaceVariant = Color(0xFFC4C6C9),
    outline = Color(0xFF8E9093),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

private val CastleTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
)

@Composable
fun CastleJobsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = CastleTypography,
        content = content
    )
}
