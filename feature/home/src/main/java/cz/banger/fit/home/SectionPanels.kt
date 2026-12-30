package cz.banger.fit.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
internal fun InsightsPanel(
    journal: SampleActivityJournal,
    onRemove: (Int) -> Unit,
    onNavigate: (ShellDestination) -> Unit,
) {
    val empty = journal.entries.isEmpty()
    JournalSummary(journal)
    if (!empty) {
        SampleJournalPanel(journal, onRemove)
    }
    if (journal.canAdd) {
        Button(
            onClick = { onNavigate(ShellDestination.ACTIVITIES) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("insights_browse_activities"),
        ) {
            Text(stringResource(if (empty) R.string.open_activities else R.string.sample_add_another))
        }
    }
    PreviewNotice()
}

@Composable
private fun JournalSummary(journal: SampleActivityJournal) {
    val empty = journal.entries.isEmpty()
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth().testTag(if (empty) "journal_empty" else "journal_summary"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.primaryContainer),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (empty) PreviewGlyph(R.drawable.banger_chart, Modifier.size(32.dp), colors.onPrimaryContainer)
            Text(
                text = if (empty) {
                    stringResource(R.string.insights_empty_title)
                } else {
                    stringResource(R.string.journal_count, journal.entries.size)
                },
                style = MaterialTheme.typography.titleLarge,
            )
            if (!empty) JournalDistribution(journal)
            Text(
                text = stringResource(
                    when {
                        empty -> R.string.insights_empty_body
                        !journal.canAdd -> R.string.sample_journal_full
                        else -> R.string.journal_order
                    },
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
