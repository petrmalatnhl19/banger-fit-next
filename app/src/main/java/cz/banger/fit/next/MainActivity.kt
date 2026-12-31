package cz.banger.fit.next

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import cz.banger.fit.designsystem.BangerTheme
import cz.banger.fit.home.AppShell
import cz.banger.fit.home.ShellAppearance
import cz.banger.fit.home.ShellDestination

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PreviewRoot() }
    }
}

@Composable
private fun MainActivity.PreviewRoot() {
    var destination by rememberSaveable { mutableStateOf(ShellDestination.HOME.name) }
    var appearance by rememberSaveable { mutableStateOf(ShellAppearance.SYSTEM.name) }
    val screen = ShellDestination.valueOf(destination)
    val mode = ShellAppearance.valueOf(appearance)
    val dark =
        when (mode) {
            ShellAppearance.SYSTEM -> isSystemInDarkTheme()
            ShellAppearance.LIGHT -> false
            ShellAppearance.DARK -> true
        }
    // AppShell paints the theme background underneath both safe drawing insets.
    LaunchedEffect(dark) {
        val style = if (dark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK)
        }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
    BackHandler(enabled = screen != ShellDestination.HOME) {
        destination = ShellDestination.HOME.name
    }
    BangerTheme(dark = dark) {
        AppShell(
            destination = screen,
            appearance = mode,
            onNavigate = { destination = it.name },
            onAppearance = { appearance = it.name },
        )
    }
}
