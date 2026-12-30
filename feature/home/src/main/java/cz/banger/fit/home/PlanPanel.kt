package cz.banger.fit.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
internal fun PlanPanel(onNavigate: (ShellDestination) -> Unit) {
    PlanEmptyCard()
    SampleWeek()
    PlanActions(onNavigate)
    PreviewNotice()
}

@Composable
private fun PlanEmptyCard() {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth().testTag("plan_empty_state"),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, colors.outline),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier.size(40.dp).background(
                        colors.primaryContainer,
                        RoundedCornerShape(16.dp),
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    PreviewGlyph(R.drawable.banger_calendar, Modifier.size(24.dp), colors.onPrimaryContainer)
                }
                Text(
                    text = stringResource(R.string.plan_empty_title),
                    modifier = Modifier.weight(1f),
                    color = colors.onSurface,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                text = stringResource(R.string.plan_empty_body),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun PlanActions(onNavigate: (ShellDestination) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.plan_available_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Button(
                onClick = { onNavigate(ShellDestination.ACTIVITIES) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("plan_browse_activities"),
            ) {
                Text(stringResource(R.string.open_activities))
            }
            OutlinedButton(
                onClick = { onNavigate(ShellDestination.INSIGHTS) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("plan_open_journal"),
            ) {
                Text(stringResource(R.string.plan_history_action))
            }
        }
    }
}
