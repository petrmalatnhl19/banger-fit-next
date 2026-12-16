package cz.banger.fit.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkOnPrimary = Color(0xFF211033)
private val DarkSurfaceVariant = Color(0xFF302140)
private val LightOnSurfaceVariant = Color(0xFF655373)
private val DarkPrimary = Color(0xFFC399F7)
private val DarkBackground = Color(0xFF100B1A)
private val DarkForeground = Color(0xFFF5EFFB)
private val DarkSurface = Color(0xFF21182F)
private val DarkOnSurfaceVariant = Color(0xFFC3B1D7)
private val DarkOutline = Color(0xFF876D9D)
private val LightPrimary = Color(0xFF6A389B)
private val LightBackground = Color(0xFFF8F3FA)
private val LightForeground = Color(0xFF24152F)
private val LightSurfaceVariant = Color(0xFFF0E7F5)
private val LightOutline = Color(0xFF806A91)

private val Dark = darkColorScheme(
    primary = DarkPrimary, onPrimary = DarkOnPrimary,
    background = DarkBackground, onBackground = DarkForeground,
    surface = DarkSurface, onSurface = DarkForeground,
    surfaceVariant = DarkSurfaceVariant, onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline
)
private val Light = lightColorScheme(
    primary = LightPrimary, onPrimary = Color.White,
    background = LightBackground, onBackground = LightForeground,
    surface = Color.White, onSurface = LightForeground,
    surfaceVariant = LightSurfaceVariant, onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline
)

@Composable
fun BangerTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}
