package cz.banger.fit.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.banger.fit.domain.SampleActivityJournal

@Composable
internal fun SampleJournalPanel(journal: SampleActivityJournal, onRemove: (Int) -> Unit) {
    Text(stringResource(R.string.sample_history), style = MaterialTheme.typography.titleLarge)
    journal.entries.forEachIndexed { index, kind ->
        val category = ActivityCategory.entries.first { it.kind == kind }
        SampleJournalRow(category, index) { onRemove(index) }
    }
}

@Composable
private fun SampleJournalRow(category: ActivityCategory, index: Int, onRemove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("sample_entry_$index"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Image(
                painter = painterResource(category.artwork),
                contentDescription = null,
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(category.label), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.sample_entry_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onRemove, modifier = Modifier.testTag("remove_sample_$index")) {
                Text(stringResource(R.string.sample_remove))
            }
        }
    }
}
