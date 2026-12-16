package cz.banger.fit.next

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cz.banger.fit.designsystem.BangerTheme
import cz.banger.fit.home.FoundationScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BangerTheme { FoundationScreen() }
        }
    }
}
