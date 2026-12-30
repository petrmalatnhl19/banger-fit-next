package cz.banger.fit.home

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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
internal fun PlanPanel(onNavigate: (ShellDestination) -> Unit) {
    SampleWeek()
    PlanActions(onNavigate)
    PreviewNotice()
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
