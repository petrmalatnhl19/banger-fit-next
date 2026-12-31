package cz.banger.fit.next

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test

class FoundationSmokeTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun offlineLicenseDialogShowsBothTextsAndCloses() {
        compose.onNodeWithTag("nav_SETTINGS").performClick()
        compose.onNodeWithTag("emoji_licenses").performScrollTo().performClick()
        val terms = hasText("Copyright 2008 Google Inc.", substring = true) and
            hasText("END OF TERMS AND CONDITIONS", substring = true)
        compose.waitUntil(10_000) { compose.onAllNodes(terms).fetchSemanticsNodes().isNotEmpty() }
        compose.onNode(terms).assertIsDisplayed()
        compose.onNodeWithTag("emoji_close").performClick()
        compose.onNodeWithTag("emoji_terms").assertDoesNotExist()
        compose.onNodeWithTag("page_SETTINGS").assertIsDisplayed()
    }

    @Test fun foundationScreenIsVisible() {
        compose.onNodeWithTag("foundation_title").assertIsDisplayed()
        compose.onNodeWithTag("page_HOME").assertIsDisplayed()
    }

    @Test fun navigationChangesDestination() {
        listOf("PLAN", "COACH", "ACTIVITIES", "INSIGHTS", "HOME").forEach { destination ->
            compose.onNodeWithTag("nav_$destination").performClick().assertIsSelected()
            compose.onNodeWithTag("page_$destination").assertIsDisplayed()
        }
        compose.onNodeWithTag("open_activities").performClick()
        compose.onNodeWithTag("page_ACTIVITIES").assertIsDisplayed()
    }

    @Test fun previewNoticeRemainsReachable() {
        compose.onNodeWithTag("preview_notice").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("open_activities").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("open_activities").performClick()
        compose.onNodeWithTag("page_ACTIVITIES").assertIsDisplayed()
        compose.onNodeWithTag("preview_notice").performScrollTo().assertIsDisplayed()
    }

    @Test fun homeShortcutsNavigate() {
        listOf("plan" to "PLAN", "insights" to "INSIGHTS").forEach { (shortcut, destination) ->
            compose.onNodeWithTag("open_$shortcut").performScrollTo().performClick()
            compose.onNodeWithTag("page_$destination").assertIsDisplayed()
            compose.onNodeWithTag("nav_HOME").performClick()
            compose.onNodeWithTag("page_HOME").assertIsDisplayed()
        }
    }

    @Test fun activityTypeSelectionShowsMatchingDetail() {
        compose.onNodeWithTag("nav_ACTIVITIES").performClick()
        listOf("WALK", "RUN", "EXERCISE", "OTHER").forEach { category ->
            compose.onNodeWithTag("activity_type_$category").performScrollTo().performClick().assertIsSelected()
            compose.onNodeWithTag("activity_detail_$category").performScrollTo().assertIsDisplayed()
        }
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("activity_type_OTHER").assertIsSelected()
    }

    @Test fun sampleJournalAddsRemovesAndResets() {
        compose.onNodeWithTag("nav_ACTIVITIES").performClick()
        compose.onNodeWithTag("activity_type_WALK").performClick()
        compose.onNodeWithTag("add_sample_activity").performScrollTo().performClick()
        compose.onNodeWithTag("page_INSIGHTS").assertIsDisplayed()
        compose.onNodeWithTag("sample_entry_0").assertIsDisplayed()
        compose.onNodeWithTag("remove_sample_0").performClick()
        compose.onNodeWithTag("sample_entry_0").assertDoesNotExist()
        compose.onNodeWithTag("insights_browse_activities").performScrollTo().performClick()
        compose.onNodeWithTag("activity_type_RUN").performClick()
        compose.onNodeWithTag("add_sample_activity").performScrollTo().performClick()
        compose.onNodeWithTag("sample_entry_0").assertIsDisplayed()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("page_INSIGHTS").assertIsDisplayed()
        compose.onNodeWithTag("sample_entry_0").assertDoesNotExist()
    }

    @Test fun sectionActionsNavigateToExpectedDestinations() {
        compose.onNodeWithTag("nav_PLAN").performClick()
        compose.onNodeWithTag("plan_browse_activities").performScrollTo().performClick()
        compose.onNodeWithTag("page_ACTIVITIES").assertIsDisplayed()
        compose.onNodeWithTag("nav_INSIGHTS").performClick()
        compose.onNodeWithTag("insights_browse_activities").performScrollTo().performClick()
        compose.onNodeWithTag("page_ACTIVITIES").assertIsDisplayed()
        compose.onNodeWithTag("nav_COACH").performClick()
        compose.onNodeWithTag("coach_return_home").performScrollTo().performClick()
        compose.onNodeWithTag("page_HOME").assertIsDisplayed()
    }

    @Test fun appearanceAndPageSurviveRecreation() {
        compose.onNodeWithTag("nav_SETTINGS").performClick()
        compose.onNodeWithTag("appearance_DARK").performClick().assertIsSelected()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("page_SETTINGS").assertIsDisplayed()
        compose.onNodeWithTag("appearance_DARK").assertIsSelected()
        compose.onNodeWithTag("appearance_LIGHT").performClick().assertIsSelected()
        compose.onNodeWithTag("appearance_SYSTEM").performClick().assertIsSelected()
    }
}
