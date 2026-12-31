package cz.banger.fit.next

import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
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

    private fun showAtDoubleFontScale(initial: ShellDestination) {
        val page = mutableStateOf(initial)
        val appearance = mutableStateOf(ShellAppearance.LIGHT)
        val activity = compose.activity
        compose.runOnIdle {
            activity.setContent {
                val density = Density(LocalDensity.current.density, fontScale = 2f)
                CompositionLocalProvider(LocalDensity provides density) {
                    BangerTheme(dark = false) {
                        AppShell(
                            destination = page.value,
                            appearance = appearance.value,
                            onNavigate = { page.value = it },
                            onAppearance = { appearance.value = it },
                        )
                    }
                }
            }
        }
    }

    @Test fun eachDayAndJournalAtDoubleFontScale() {
        showAtDoubleFontScale(ShellDestination.PLAN)
        val kinds = listOf("WALK", "REST", "EXERCISE", "REST", "RUN", "WALK", "REST")
        kinds.forEachIndexed { index, kind ->
            compose.onNodeWithTag("week_day_$index").performScrollTo().assertIsDisplayed().performClick()
            compose.onNodeWithTag("week_day_$index").assertIsSelected()
            compose.onNodeWithTag("week_detail_$kind").performScrollTo().assertIsDisplayed()
        }
        compose.onNodeWithTag("plan_open_journal").performScrollTo().performClick()
        compose.onNodeWithTag("page_INSIGHTS").assertIsDisplayed()
    }

    @Test fun bothChoicesOpenAtDoubleFontScale() {
        showAtDoubleFontScale(ShellDestination.HOME)
        compose.onNodeWithTag("open_rest").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("rest_close").assertIsDisplayed().performClick()
        compose.onNodeWithTag("open_activities").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("page_ACTIVITIES").assertIsDisplayed()
    }
    @Test fun walkAtDoubleFontScale() = selectAndAdd("WALK")

    @Test fun runAtDoubleFontScale() = selectAndAdd("RUN")

    @Test fun exerciseAtDoubleFontScale() = selectAndAdd("EXERCISE")

    @Test fun lastActivityCanBeSelectedAndAddedAtDoubleFontScale() = selectAndAdd("OTHER")

    private fun selectAndAdd(category: String) {

        showAtDoubleFontScale(ShellDestination.ACTIVITIES)
        compose.onNodeWithTag("preview_header_status").assertIsDisplayed()
        compose.onNodeWithTag("activity_type_$category").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("activity_type_$category").assertIsSelected()
        compose.onNodeWithTag("add_sample_activity").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("page_INSIGHTS").assertIsDisplayed()
        compose.onNodeWithTag("sample_entry_0").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("share_$category", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("remove_sample_0").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("sample_entry_0").assertDoesNotExist()
        compose.onNodeWithTag("insights_browse_activities").performScrollTo().assertIsDisplayed()
    }
    @Test fun settingsPreferencesRemainReachableAtDoubleFontScale() {
        showAtDoubleFontScale(ShellDestination.SETTINGS)
        compose.onNodeWithTag("appearance_DARK").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("appearance_DARK").assertIsSelected()
        compose.onNodeWithTag("portrait_switch").performScrollTo().assertIsOn().performClick().assertIsOff()
        compose.onNodeWithTag("preview_notice").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("appearance_LIGHT").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithTag("portrait_switch").performScrollTo().assertIsOff().performClick().assertIsOn()
    }
}
