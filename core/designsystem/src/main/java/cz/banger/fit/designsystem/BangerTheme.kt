package cz.banger.fit.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object BangerShapes {
    val hero = RoundedCornerShape(28.dp)
    val summary = RoundedCornerShape(24.dp)
    val card = RoundedCornerShape(20.dp)
    val control = RoundedCornerShape(16.dp)
    val artwork = RoundedCornerShape(14.dp)
    val compactArtwork = RoundedCornerShape(12.dp)
    val navigationItem = RoundedCornerShape(18.dp)
    val navigationPanel = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
}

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

private const val DARK_PRIMARY_CONTAINER = 0xFF3B245BL
private const val DARK_ON_PRIMARY_CONTAINER = 0xFFF6E9FFL
private const val LIGHT_PRIMARY_CONTAINER = 0xFFEADAF8L
private const val LIGHT_ON_PRIMARY_CONTAINER = 0xFF32154FL

private const val DARK_REST = 0xFFB7CBBEL
private const val DARK_REST_CONTAINER = 0xFF213438L
private const val LIGHT_REST = 0xFF305D50L
private const val LIGHT_REST_CONTAINER = 0xFFE1EFE9L

private val Dark =
    darkColorScheme(
        primary = Color(DARK_PRIMARY),
        tertiary = Color(DARK_REST),
        tertiaryContainer = Color(DARK_REST_CONTAINER),
        onPrimary = Color(DARK_ON_PRIMARY),
        primaryContainer = Color(DARK_PRIMARY_CONTAINER),
        onPrimaryContainer = Color(DARK_ON_PRIMARY_CONTAINER),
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
        tertiary = Color(LIGHT_REST),
        tertiaryContainer = Color(LIGHT_REST_CONTAINER),
        onPrimary = Color.White,
        primaryContainer = Color(LIGHT_PRIMARY_CONTAINER),
        onPrimaryContainer = Color(LIGHT_ON_PRIMARY_CONTAINER),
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
