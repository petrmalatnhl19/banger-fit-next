package cz.banger.fit.home

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.banger.fit.domain.SampleActivityJournal

@Composable
internal fun PlanPanel(onNavigate: (ShellDestination) -> Unit) {
    SectionStateCard(
        title = R.string.plan_empty_title,
        body = R.string.plan_empty_body,
        action = R.string.open_activities,
        tag = "plan_browse_activities",
    ) { onNavigate(ShellDestination.ACTIVITIES) }
    PreviewNotice()
}

@Composable
internal fun InsightsPanel(
    journal: SampleActivityJournal,
    onRemove: (Int) -> Unit,
    onNavigate: (ShellDestination) -> Unit,
) {
    if (journal.entries.isNotEmpty()) {
        SampleJournalPanel(journal, onRemove)
    }
    SectionStateCard(
        title = if (journal.entries.isEmpty()) R.string.insights_empty_title else R.string.sample_add_another,
        body = R.string.insights_empty_body,
        action = R.string.open_activities,
        tag = "insights_browse_activities",
    ) { onNavigate(ShellDestination.ACTIVITIES) }
    PreviewNotice()
}

@Composable
internal fun CoachPanel(onNavigate: (ShellDestination) -> Unit) {
    SectionStateCard(
        title = R.string.coach_unavailable_title,
        body = R.string.coach_unavailable_body,
        action = R.string.nav_home,
        tag = "coach_return_home",
    ) { onNavigate(ShellDestination.HOME) }
    PreviewNotice()
}

@Composable
private fun SectionStateCard(
    @StringRes title: Int,
    @StringRes body: Int,
    @StringRes action: Int,
    tag: String,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(body), style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(tag),
            ) {
                Text(stringResource(action))
            }
        }
    }
}
