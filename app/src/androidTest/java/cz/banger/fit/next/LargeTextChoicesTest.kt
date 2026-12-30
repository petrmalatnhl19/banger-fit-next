package cz.banger.fit.next

import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import cz.banger.fit.designsystem.BangerTheme
import cz.banger.fit.home.AppShell
import cz.banger.fit.home.ShellAppearance
import cz.banger.fit.home.ShellDestination
import org.junit.Rule
import org.junit.Test

class LargeTextChoicesTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun bothChoicesOpenAtDoubleFontScale() {
        val page = mutableStateOf(ShellDestination.HOME)
        val activity = compose.activity
        compose.runOnIdle {
            activity.setContent {
                val density = Density(LocalDensity.current.density, fontScale = 2f)
                CompositionLocalProvider(LocalDensity provides density) {
                    BangerTheme(dark = false) {
                        AppShell(
                            destination = page.value,
                            appearance = ShellAppearance.LIGHT,
                            onNavigate = { page.value = it },
                            onAppearance = {},
                        )
                    }
                }
            }
        }
        compose.onNodeWithTag("open_rest").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("rest_close").assertIsDisplayed().performClick()
        compose.onNodeWithTag("open_activities").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("page_ACTIVITIES").assertIsDisplayed()
    }
}
