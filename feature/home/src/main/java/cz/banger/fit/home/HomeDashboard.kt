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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
internal fun HomeDashboard(onNavigate: (ShellDestination) -> Unit) {
    HomeActivitiesCard { onNavigate(ShellDestination.ACTIVITIES) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.home_shortcuts), style = MaterialTheme.typography.titleMedium)
            HomeShortcut(R.string.nav_plan, "open_plan") { onNavigate(ShellDestination.PLAN) }
            HomeShortcut(R.string.nav_insights, "open_insights") { onNavigate(ShellDestination.INSIGHTS) }
        }
    }
    PreviewNotice()
}

@Composable
private fun HomeActivitiesCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.preview_title), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.preview_description), style = MaterialTheme.typography.bodyLarge)
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("open_activities"),
            ) {
                Text(stringResource(R.string.open_activities))
            }
        }
    }
}

@Composable
private fun HomeShortcut(
    @StringRes label: Int,
    tag: String,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(tag),
    ) {
        Text(stringResource(label))
    }
}
