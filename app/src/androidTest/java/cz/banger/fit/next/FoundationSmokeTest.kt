package cz.banger.fit.next

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Rule
import org.junit.Test

class FoundationSmokeTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun foundationScreenIsVisible() {
        compose.onNodeWithTag("foundation_title").assertIsDisplayed()
    }
}
