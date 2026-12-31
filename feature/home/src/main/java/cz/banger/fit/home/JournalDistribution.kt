package cz.banger.fit.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cz.banger.fit.domain.SampleActivityJournal

@Composable
internal fun JournalDistribution(journal: SampleActivityJournal) {
    val total = journal.entries.size
    if (total == 0) return
    val counts = journal.entries.groupingBy { it }.eachCount()
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.journal_share_title),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            style = MaterialTheme.typography.titleSmall,
        )
        ActivityCategory.entries.forEach { category ->
            CategoryShare(category, counts[category.kind] ?: 0, total)
        }
    }
}

@Composable
private fun CategoryShare(category: ActivityCategory, count: Int, total: Int) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (LocalDensity.current.fontScale <= MAX_BALANCED_FONT_SCALE) {
            PreviewGlyph(category.icon, Modifier.size(20.dp), colors.onPrimaryContainer)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(category.label),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onPrimaryContainer,
            )
            Box(Modifier.fillMaxWidth().height(6.dp).background(colors.surface, CircleShape)) {
                if (count > 0) {
                    Box(
                        Modifier.fillMaxWidth(count.toFloat() / total)
                            .height(6.dp).background(colors.primary, CircleShape),
                    )
                }
            }
        }
        Text(
            text = stringResource(R.string.journal_share, count, total),
            modifier = Modifier.testTag("share_${category.name}"),
            color = colors.onPrimaryContainer,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}
