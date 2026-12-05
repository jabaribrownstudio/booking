package com.jabaribrownstudio.admin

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

private val Light = lightColorScheme(
    primary = Color(0xFF0A0A0A), onPrimary = Color.White,
    primaryContainer = Color(0xFFE6E6E6), onPrimaryContainer = Color(0xFF0A0A0A),
    secondary = Color(0xFF5E5E5E), secondaryContainer = Color(0xFFE6E6E6), onSecondaryContainer = Color(0xFF0A0A0A),
    background = Color(0xFFF2F2F2), onBackground = Color(0xFF0A0A0A),
    surface = Color.White, onSurface = Color(0xFF0A0A0A),
    surfaceVariant = Color(0xFFE9E9E9), onSurfaceVariant = Color(0xFF6B6B6B),
    surfaceContainerLow = Color.White, surfaceContainer = Color.White, surfaceContainerHigh = Color(0xFFF0F0F0), surfaceContainerHighest = Color(0xFFE9E9E9),
    outline = Color(0xFFB5B5B5), outlineVariant = Color(0xFFDDDDDD),
    error = Color(0xFFB3261E)
)

private val Dark = darkColorScheme(
    primary = Color.White, onPrimary = Color(0xFF0A0A0A),
    primaryContainer = Color(0xFF2E2E2E), onPrimaryContainer = Color(0xFFF2F2F2),
    secondary = Color(0xFFB0B0B0), secondaryContainer = Color(0xFF2E2E2E), onSecondaryContainer = Color(0xFFF2F2F2),
    background = Color(0xFF0A0A0A), onBackground = Color(0xFFF2F2F2),
    surface = Color(0xFF1A1A1A), onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF262626), onSurfaceVariant = Color(0xFF9A9A9A),
    surfaceContainerLow = Color(0xFF1A1A1A), surfaceContainer = Color(0xFF1E1E1E), surfaceContainerHigh = Color(0xFF262626), surfaceContainerHighest = Color(0xFF2E2E2E),
    outline = Color(0xFF666666), outlineVariant = Color(0xFF333333),
    error = Color(0xFFF2B8B5)
)

object StatusColors {
    fun fg(status: String, dark: Boolean): Color = when (status) {
        "Confirmed" -> if (dark) Color(0xFF0A0A0A) else Color.White
        "Pending" -> if (dark) Color(0xFFF2F2F2) else Color(0xFF0A0A0A)
        else -> if (dark) Color(0xFF9A9A9A) else Color(0xFF6B6B6B)
    }
    fun bg(status: String, dark: Boolean): Color = when (status) {
        "Confirmed" -> if (dark) Color.White else Color(0xFF0A0A0A)
        "Pending" -> if (dark) Color(0xFF333333) else Color(0xFFE2E2E2)
        else -> if (dark) Color(0xFF262626) else Color(0xFFEDEDED)
    }
}

@Composable
fun StudioTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (dark) Dark else Light,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(22.dp), extraLarge = RoundedCornerShape(28.dp)
        ),
        typography = Typography(
            displaySmall = TextStyle(fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.8).sp),
            headlineMedium = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
            titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
            titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
            bodyLarge = TextStyle(fontSize = 16.sp),
            bodyMedium = TextStyle(fontSize = 14.sp),
            labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
            labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
            labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.6.sp)
        ),
        content = content
    )
}
