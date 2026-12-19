package cz.banger.fit.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private const val DARK_ON_PRIMARY = 0xFF211033L
private const val DARK_SURFACE_VARIANT = 0xFF302140L
private const val LIGHT_ON_SURFACE_VARIANT = 0xFF655373L
private const val DARK_PRIMARY = 0xFFC399F7L
private const val DARK_BACKGROUND = 0xFF100B1AL
private const val DARK_FOREGROUND = 0xFFF5EFFBL
private const val DARK_SURFACE = 0xFF21182FL
private const val DARK_ON_SURFACE_VARIANT = 0xFFC3B1D7L
private const val DARK_OUTLINE = 0xFF876D9DL
private const val LIGHT_PRIMARY = 0xFF6A389BL
private const val LIGHT_BACKGROUND = 0xFFF8F3FAL
private const val LIGHT_FOREGROUND = 0xFF24152FL
private const val LIGHT_SURFACE_VARIANT = 0xFFF0E7F5L
private const val LIGHT_OUTLINE = 0xFF806A91L

private val Dark =
    darkColorScheme(
        primary = Color(DARK_PRIMARY),
        onPrimary = Color(DARK_ON_PRIMARY),
        background = Color(DARK_BACKGROUND),
        onBackground = Color(DARK_FOREGROUND),
        surface = Color(DARK_SURFACE),
        onSurface = Color(DARK_FOREGROUND),
        surfaceVariant = Color(DARK_SURFACE_VARIANT),
        onSurfaceVariant = Color(DARK_ON_SURFACE_VARIANT),
        outline = Color(DARK_OUTLINE),
    )
private val Light =
    lightColorScheme(
        primary = Color(LIGHT_PRIMARY),
        onPrimary = Color.White,
        background = Color(LIGHT_BACKGROUND),
        onBackground = Color(LIGHT_FOREGROUND),
        surface = Color.White,
        onSurface = Color(LIGHT_FOREGROUND),
        surfaceVariant = Color(LIGHT_SURFACE_VARIANT),
        onSurfaceVariant = Color(LIGHT_ON_SURFACE_VARIANT),
        outline = Color(LIGHT_OUTLINE),
    )

@Composable
fun BangerTheme(
    dark: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(colorScheme = if (dark) Dark else Light, typography = bangerTypography, content = content)
}
