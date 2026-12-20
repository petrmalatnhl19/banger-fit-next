package cz.banger.fit.home

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp

@Composable
internal fun HomeDashboard(onNavigate: (ShellDestination) -> Unit) {
    HomeActivitiesCard { onNavigate(ShellDestination.ACTIVITIES) }
    Text(
        stringResource(R.string.home_shortcuts),
        style = MaterialTheme.typography.titleMedium,
    )
    HomeShortcut(R.string.nav_plan, R.string.plan_shortcut, "open_plan") {
        onNavigate(ShellDestination.PLAN)
    }
    HomeShortcut(R.string.nav_insights, R.string.insights_shortcut, "open_insights") {
        onNavigate(ShellDestination.INSIGHTS)
    }
    PreviewNotice()
}

@Composable
private fun HomeActivitiesCard(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.primaryContainer),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.linearGradient(listOf(colors.primaryContainer, colors.surfaceVariant)))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                stringResource(R.string.preview_title),
                color = colors.onPrimaryContainer,
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                stringResource(R.string.preview_description),
                color = colors.onSurface,
                style = MaterialTheme.typography.bodyMedium,
            )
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
    @StringRes description: Int,
    tag: String,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag(tag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(label), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                stringResource(R.string.shortcut_arrow),
                modifier = Modifier.clearAndSetSemantics {},
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
