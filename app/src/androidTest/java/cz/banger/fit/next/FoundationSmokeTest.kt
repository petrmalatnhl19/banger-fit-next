package cz.banger.fit.next

import android.content.res.Configuration
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.view.WindowCompat
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FoundationSmokeTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun systemBarsFollowAppAppearance() {
        compose.onNodeWithTag("nav_SETTINGS").performClick()
        val night = Configuration.UI_MODE_NIGHT_YES
        val mask = Configuration.UI_MODE_NIGHT_MASK
        val systemDark = (compose.activity.resources.configuration.uiMode and mask) == night
        fun verifyBars(dark: Boolean) {
            compose.runOnIdle {
                val window = compose.activity.window
                val bars = WindowCompat.getInsetsController(window, window.decorView)
                assertEquals("Status bar", !dark, bars.isAppearanceLightStatusBars)
                assertEquals("Navigation bar", !dark, bars.isAppearanceLightNavigationBars)
            }
        }
        fun choose(mode: String, dark: Boolean) {
            compose.onNodeWithTag("appearance_$mode").performScrollTo().performClick().assertIsSelected()
            verifyBars(dark)
        }
        choose("LIGHT", false)
        choose("DARK", true)
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("appearance_DARK").assertIsSelected()
        verifyBars(true)
        choose("LIGHT", false)
        choose("SYSTEM", systemDark)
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

    @Test fun settingsIsSelectedOutsideTheBottomTabs() {
        compose.onNodeWithTag("nav_COACH").performClick().assertIsSelected()
        compose.onNodeWithTag("nav_SETTINGS").performClick().assertIsSelected()
        listOf("HOME", "PLAN", "COACH", "ACTIVITIES", "INSIGHTS").forEach { tab ->
            compose.onNodeWithTag("nav_$tab").assertIsNotSelected()
        }
        compose.onNodeWithTag("preview_notice").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("nav_HOME").performClick().assertIsSelected()
        compose.onNodeWithTag("nav_SETTINGS").assertIsNotSelected()
    }

    @Test fun previewNoticeRemainsReachable() {
        compose.onNodeWithTag("preview_notice").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("open_activities").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("open_activities").performClick()
        compose.onNodeWithTag("page_ACTIVITIES").assertIsDisplayed()
        compose.onNodeWithTag("preview_notice").performScrollTo().assertIsDisplayed()
    }

    @Test fun previewStatusRemainsVisibleAcrossPagesAndScroll() {
        compose.onNodeWithTag("preview_header_status").assertIsDisplayed()
        compose.onNodeWithTag("preview_notice").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("preview_header_status").assertIsDisplayed()
        listOf("PLAN", "COACH", "ACTIVITIES", "INSIGHTS", "SETTINGS", "HOME").forEach { destination ->
            compose.onNodeWithTag("nav_$destination").performClick()
            compose.onNodeWithTag("page_$destination").assertIsDisplayed()
            compose.onNodeWithTag("preview_header_status").assertIsDisplayed()
        }
    }

    private fun assertEmptyJournalLink() {
        val label = compose.activity.getString(cz.banger.fit.home.R.string.plan_history_action)
        compose.onNodeWithTag("open_insights").assertTextContains(label)
    }

    @Test fun dayChoicesAppearAboveEmptyJournal() {
        assertEmptyJournalLink()
        val link = compose.onNodeWithTag("open_insights").assertIsDisplayed().fetchSemanticsNode()
        listOf("open_activities", "open_rest").forEach { tag ->
            val choice = compose.onNodeWithTag(tag).assertIsDisplayed().fetchSemanticsNode()
            check(choice.boundsInRoot.bottom <= link.boundsInRoot.top)
        }
    }

    @Test fun restDialogLeavesTheJournalEmpty() {
        compose.onNodeWithTag("open_rest").performScrollTo().performClick()
        compose.onNodeWithTag("rest_message").assertIsDisplayed()
        compose.onNodeWithTag("rest_close").performClick()
        compose.onNodeWithTag("rest_message").assertDoesNotExist()
        compose.onNodeWithTag("nav_HOME").assertIsSelected()
        compose.onNodeWithTag("nav_INSIGHTS").performClick()
        compose.onNodeWithTag("journal_empty").performScrollTo().assertIsDisplayed()
    }

    @Test fun homeSummaryTracksJournalChanges() {
        assertEmptyJournalLink()
        compose.onNodeWithTag("open_activities").performScrollTo().performClick()
        compose.onNodeWithTag("activity_type_WALK").performScrollTo().performClick()
        compose.onNodeWithTag("add_sample_activity").performScrollTo().performClick()
        compose.onNodeWithTag("nav_HOME").performClick()
        compose.onNodeWithTag("open_insights").assertTextContains("1", substring = true).performClick()
        compose.onNodeWithTag("remove_sample_0").performScrollTo().performClick()
        compose.onNodeWithTag("nav_HOME").performClick()
        assertEmptyJournalLink()
    }

    @Test fun homeShortcutsNavigate() {
        listOf("coach" to "COACH", "plan" to "PLAN", "insights" to "INSIGHTS").forEach { (shortcut, destination) ->
            compose.onNodeWithTag("nav_$destination").assertIsNotSelected()
            compose.onNodeWithTag("open_$shortcut").performScrollTo().performClick()
            compose.onNodeWithTag("page_$destination").assertIsDisplayed()
            compose.onNodeWithTag("nav_$destination").assertIsSelected()
            compose.onNodeWithTag("nav_HOME").performClick().assertIsSelected()
            compose.onNodeWithTag("page_HOME").assertIsDisplayed()
            compose.onNodeWithTag("nav_$destination").assertIsNotSelected()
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

    @Test fun activitySwitchShowsOnlyCurrentDetailWithoutManualScroll() {
        compose.onNodeWithTag("nav_ACTIVITIES").performClick()
        compose.onNodeWithTag("add_sample_activity").assertDoesNotExist()
        compose.onNodeWithTag("activity_type_WALK").performClick()
        compose.onNodeWithTag("activity_detail_WALK").assertIsDisplayed()
        compose.onNodeWithTag("add_sample_activity").assertIsDisplayed()
        compose.onNodeWithTag("activity_type_OTHER").performScrollTo().performClick()
        compose.onNodeWithTag("activity_detail_WALK").assertDoesNotExist()
        compose.onNodeWithTag("activity_detail_OTHER").assertIsDisplayed()
        compose.onNodeWithTag("add_sample_activity").assertIsDisplayed()
    }

    @Test fun journalSummaryTracksRemovalUntilEmpty() {
        compose.onNodeWithTag("nav_INSIGHTS").performClick()
        compose.onNodeWithTag("journal_empty").assertIsDisplayed()
        listOf("WALK", "RUN").forEach { kind ->
            compose.onNodeWithTag("insights_browse_activities").performScrollTo().performClick()
            compose.onNodeWithTag("activity_type_$kind").performScrollTo().performClick()
            compose.onNodeWithTag("add_sample_activity").performScrollTo().performClick()
            compose.onNodeWithTag("journal_summary").assertIsDisplayed()
            compose.onNodeWithTag("journal_empty").assertDoesNotExist()
        }
        compose.onNodeWithTag("sample_entry_1").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("remove_sample_0").performScrollTo().performClick()
        compose.onNodeWithTag("sample_entry_1").assertDoesNotExist()
        compose.onNodeWithTag("remove_sample_0").performScrollTo().performClick()
        compose.onNodeWithTag("journal_summary").assertDoesNotExist()
        compose.onNodeWithTag("journal_empty").performScrollTo().assertIsDisplayed()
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
        compose.onNodeWithTag("coach_return_home").assertDoesNotExist()
        compose.onNodeWithTag("nav_HOME").assertIsDisplayed().performClick()
        compose.onNodeWithTag("page_HOME").assertIsDisplayed()
    }

    @Test fun planPreviewKeepsJournalAndPlanningSeparate() {
        compose.onNodeWithTag("nav_PLAN").performClick().assertIsSelected()
        compose.onNodeWithTag("week_day_0").assertIsDisplayed()
        compose.onNodeWithTag("plan_open_journal").performScrollTo().performClick()
        compose.onNodeWithTag("page_INSIGHTS").assertIsDisplayed()
        compose.onNodeWithTag("nav_INSIGHTS").assertIsSelected()
        compose.onNodeWithTag("insights_browse_activities").performScrollTo().performClick()
        compose.onNodeWithTag("activity_type_WALK").performScrollTo().performClick()
        compose.onNodeWithTag("add_sample_activity").performScrollTo().performClick()
        compose.onNodeWithTag("sample_entry_0").assertIsDisplayed()
        compose.onNodeWithTag("nav_PLAN").performClick().assertIsSelected()
        compose.onNodeWithTag("week_day_0").assertIsDisplayed()
        compose.onNodeWithTag("plan_open_journal").performScrollTo().performClick()
        compose.onNodeWithTag("sample_entry_0").assertIsDisplayed()
    }

    @Test fun coachPreviewActionsStayNavigationOnly() {
        compose.onNodeWithTag("nav_COACH").performClick().assertIsSelected()
        compose.onNodeWithTag("coach_inactive_state").assertIsDisplayed()
        compose.onNodeWithTag("coach_browse_activities").performScrollTo().performClick()
        compose.onNodeWithTag("page_ACTIVITIES").assertIsDisplayed()
        compose.onNodeWithTag("nav_ACTIVITIES").assertIsSelected()
        compose.onNodeWithTag("nav_COACH").performClick().assertIsSelected()
        compose.onNodeWithTag("coach_inactive_state").assertIsDisplayed()
        compose.onNodeWithTag("coach_return_home").assertDoesNotExist()
        compose.onNodeWithTag("nav_HOME").assertIsDisplayed().performClick()
        compose.onNodeWithTag("page_HOME").assertIsDisplayed()
        compose.onNodeWithTag("nav_HOME").assertIsSelected()
    }

    @Test fun appearanceSelectionIsExclusiveAcrossNavigation() {
        val modes = listOf("LIGHT", "DARK", "SYSTEM")
        compose.onNodeWithTag("nav_SETTINGS").performClick()
        modes.forEach { mode ->
            compose.onNodeWithTag("appearance_$mode").performScrollTo().performClick()
            compose.onNodeWithTag("nav_HOME").performClick()
            compose.onNodeWithTag("nav_SETTINGS").performClick()
            compose.onNodeWithTag("appearance_$mode").assertIsSelected()
            modes.filterNot { it == mode }.forEach { other ->
                compose.onNodeWithTag("appearance_$other").assertIsNotSelected()
            }
        }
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

    @Test fun sampleWeekSelectionShowsMatchingDetail() {
        compose.onNodeWithTag("nav_PLAN").performClick()
        compose.onNodeWithTag("week_day_0").assertIsSelected()
        listOf("WALK", "REST", "EXERCISE", "REST", "RUN", "WALK", "REST").forEachIndexed { index, kind ->
            compose.onNodeWithTag("week_day_$index").performScrollTo().performClick().assertIsSelected()
            compose.onNodeWithTag("week_detail_$kind").performScrollTo().assertIsDisplayed()
        }
        compose.onNodeWithTag("week_day_0").assertIsNotSelected()
    }

    @Test fun coachOpensSampleWeek() {
        compose.onNodeWithTag("nav_COACH").performClick()
        compose.onNodeWithTag("coach_open_plan").performScrollTo().performClick()
        compose.onNodeWithTag("nav_PLAN").assertIsSelected()
        compose.onNodeWithTag("week_day_0").assertIsDisplayed()
    }

    private fun assertShare(kind: String, count: Int, total: Int) {
        val label = compose.activity.getString(cz.banger.fit.home.R.string.journal_share, count, total)
        compose.onNodeWithTag("share_$kind", useUnmergedTree = true).assertTextContains(label)
    }

    @Test fun categoryCountsTrackDuplicatesAndRemoval() {
        compose.onNodeWithTag("nav_INSIGHTS").performClick()
        repeat(2) {
            compose.onNodeWithTag("insights_browse_activities").performScrollTo().performClick()
            compose.onNodeWithTag("activity_type_WALK").performScrollTo().performClick()
            compose.onNodeWithTag("add_sample_activity").performScrollTo().performClick()
        }
        assertShare("WALK", 2, 2)
        assertShare("RUN", 0, 2)
        compose.onNodeWithTag("remove_sample_0").performScrollTo().performClick()
        assertShare("WALK", 1, 1)
        compose.onNodeWithTag("remove_sample_0").performScrollTo().performClick()
        compose.onNodeWithTag("share_WALK", useUnmergedTree = true).assertDoesNotExist()
    }
}
