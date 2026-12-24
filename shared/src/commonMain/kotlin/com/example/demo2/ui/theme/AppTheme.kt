package com.example.demo2.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF3355CC),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE3FF),
    onPrimaryContainer = Color(0xFF00174B),
    secondary = Color(0xFF555E7B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDBE2FF),
    onSecondaryContainer = Color(0xFF121B35),
    background = Color(0xFFF6F7FB),
    onBackground = Color(0xFF191C24),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF191C24),
    surfaceVariant = Color(0xFFECEEF6),
    onSurfaceVariant = Color(0xFF4F5668),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F6FB),
    surfaceContainer = Color(0xFFEDEFF7),
    surfaceContainerHigh = Color(0xFFE6E9F2),
    outline = Color(0xFF73798A),
    outlineVariant = Color(0xFFD5D9E4),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFB5C4FF),
    onPrimary = Color(0xFF00297A),
    primaryContainer = Color(0xFF1B3A99),
    onPrimaryContainer = Color(0xFFDCE3FF),
    secondary = Color(0xFFBFC6E2),
    onSecondary = Color(0xFF28304A),
    secondaryContainer = Color(0xFF3E4662),
    onSecondaryContainer = Color(0xFFDBE2FF),
    background = Color(0xFF10131A),
    onBackground = Color(0xFFE2E5EE),
    surface = Color(0xFF161A23),
    onSurface = Color(0xFFE2E5EE),
    surfaceVariant = Color(0xFF232836),
    onSurfaceVariant = Color(0xFFAEB5C7),
    surfaceContainerLowest = Color(0xFF0D1016),
    surfaceContainerLow = Color(0xFF161A23),
    surfaceContainer = Color(0xFF1B202B),
    surfaceContainerHigh = Color(0xFF232836),
    outline = Color(0xFF8A91A3),
    outlineVariant = Color(0xFF333949),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

private val AppTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 24.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.Normal,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
    ),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
