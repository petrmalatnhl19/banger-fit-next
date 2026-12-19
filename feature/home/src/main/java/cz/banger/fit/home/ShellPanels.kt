package cz.banger.fit.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
internal fun ShellHome(onNavigate: (ShellDestination) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.preview_title), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.preview_description), style = MaterialTheme.typography.bodyLarge)
            Button(
                onClick = { onNavigate(ShellDestination.ACTIVITIES) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("open_activities"),
            ) {
                Text(stringResource(R.string.open_activities))
            }
        }
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.appearance_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.appearance_description))
            OutlinedButton(
                onClick = { onNavigate(ShellDestination.SETTINGS) },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.nav_settings))
            }
        }
    }
    PreviewNotice()
}

@Composable
internal fun PreviewNotice() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.preview_status), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.foundation_status))
            Text(stringResource(R.string.foundation_no_data), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun AppearancePanel(
    current: ShellAppearance,
    onAppearance: (ShellAppearance) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp).selectableGroup()) {
            Text(stringResource(R.string.appearance_title), style = MaterialTheme.typography.titleMedium)
            ShellAppearance.entries.forEach { option ->
                Row(
                    modifier =
                        Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .selectable(
                                selected = current == option,
                                role = Role.RadioButton,
                                onClick = { onAppearance(option) },
                            )
                            .testTag("appearance_${option.name}")
                            .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RadioButton(selected = current == option, onClick = null)
                    Text(stringResource(option.label))
                }
            }
        }
    }
    PreviewNotice()
}
