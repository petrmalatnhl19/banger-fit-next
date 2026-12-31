package cz.banger.fit.next

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test

class PortraitPreferenceTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun portraitPreferenceIsSharedAndSurvivesRecreation() {
        val portrait = compose.onNodeWithTag("coach_portrait", useUnmergedTree = true)
        val toggle = compose.onNodeWithTag("portrait_switch")
        portrait.assertIsDisplayed()
        compose.onNodeWithTag("nav_SETTINGS").performClick()
        toggle.performScrollTo().assertIsOn().performClick().assertIsOff()
        compose.activityRule.scenario.recreate()
        toggle.performScrollTo().assertIsOff()
        compose.onNodeWithTag("nav_HOME").performClick()
        portrait.assertDoesNotExist()
        compose.onNodeWithTag("open_coach").performScrollTo().performClick()
        compose.onNodeWithTag("coach_inactive_state").assertIsDisplayed()
        portrait.assertDoesNotExist()
        compose.onNodeWithTag("coach_open_plan").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("page_PLAN").assertIsDisplayed()
        compose.onNodeWithTag("nav_SETTINGS").performClick()
        toggle.performScrollTo().performClick().assertIsOn()
        compose.onNodeWithTag("nav_COACH").performClick()
        portrait.assertIsDisplayed()
        compose.onNodeWithTag("nav_HOME").performClick()
        portrait.assertIsDisplayed()
    }
}
