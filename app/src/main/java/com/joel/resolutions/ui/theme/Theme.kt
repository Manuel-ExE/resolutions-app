package com.joel.resolutions.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Blue = Color(0xFF2E7BE4)
private val BlueDeep = Color(0xFF07336D)
private val BlueSoft = Color(0xFFDCE8FF)

private val ResolutionColors = lightColorScheme(
    primary = Blue, onPrimary = Color.White,
    primaryContainer = BlueSoft, onPrimaryContainer = BlueDeep,
    secondary = Color(0xFF5B8DEF), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3EDFF), onSecondaryContainer = BlueDeep,
    tertiary = Color(0xFF41A66A), onTertiary = Color.White,
    background = Color(0xFFFBFCFF), onBackground = Color(0xFF1B2333),
    surface = Color.White, onSurface = Color(0xFF1B2333),
    surfaceVariant = Color(0xFFEDF1F8), onSurfaceVariant = Color(0xFF7A8194),
    outline = Color(0xFFC4CBD9),
    error = Color(0xFFE15B5B)
)

private val ResolutionDarkColors = darkColorScheme(
    primary = Color(0xFF8FBAFF), onPrimary = Color(0xFF002E63),
    primaryContainer = Color(0xFF1D4F91), onPrimaryContainer = Color(0xFFDCE8FF),
    secondary = Color(0xFFA9C6FF), onSecondary = Color(0xFF0B2A55),
    secondaryContainer = Color(0xFF24406B), onSecondaryContainer = Color(0xFFDCE8FF),
    tertiary = Color(0xFF7FD6A4), onTertiary = Color(0xFF0B3B24),
    background = Color(0xFF101219), onBackground = Color(0xFFE7EAF3),
    surface = Color(0xFF191C26), onSurface = Color(0xFFE7EAF3),
    surfaceVariant = Color(0xFF2A2E3C), onSurfaceVariant = Color(0xFFB4B9C9),
    outline = Color(0xFF4A4F60),
    error = Color(0xFFFF8B8B)
)

private val ResolutionShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp)
)

@Composable fun ResolutionsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) ResolutionDarkColors else ResolutionColors,
        shapes = ResolutionShapes,
        content = content
    )
}
