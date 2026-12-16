package cz.banger.fit.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Dark = darkColorScheme(
    primary = Color(0xFFC399F7), onPrimary = Color(0xFF211033),
    background = Color(0xFF100B1A), onBackground = Color(0xFFF5EFFB),
    surface = Color(0xFF21182F), onSurface = Color(0xFFF5EFFB),
    surfaceVariant = Color(0xFF302140), onSurfaceVariant = Color(0xFFC3B1D7),
    outline = Color(0xFF876D9D)
)
private val Light = lightColorScheme(
    primary = Color(0xFF6A389B), onPrimary = Color.White,
    background = Color(0xFFF8F3FA), onBackground = Color(0xFF24152F),
    surface = Color.White, onSurface = Color(0xFF24152F),
    surfaceVariant = Color(0xFFF0E7F5), onSurfaceVariant = Color(0xFF655373),
    outline = Color(0xFF806A91)
)

@Composable
fun BangerTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}
