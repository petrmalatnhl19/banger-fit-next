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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

private enum class ActivityCategory(val label: Int, val description: Int) {
    WALK(R.string.activity_walk, R.string.activity_walk_description),
    RUN(R.string.activity_run, R.string.activity_run_description),
    EXERCISE(R.string.activity_exercise, R.string.activity_exercise_description),
    OTHER(R.string.activity_other, R.string.activity_other_description),
}

@Composable
internal fun ActivitiesPanel() {
    var selectedName by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = ActivityCategory.entries.firstOrNull { it.name == selectedName }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp).selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(stringResource(R.string.activity_type), style = MaterialTheme.typography.titleMedium)
            ActivityCategory.entries.forEach { category ->
                ActivityCategoryRow(category, category == selected) { selectedName = category.name }
            }
        }
    }
    selected?.let { ActivityCategoryDetail(it) }
    PreviewNotice()
}

@Composable
private fun ActivityCategoryRow(
    category: ActivityCategory,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .testTag("activity_type_${category.name}")
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(stringResource(category.label), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ActivityCategoryDetail(category: ActivityCategory) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("activity_detail_${category.name}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(category.label), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(category.description), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(R.string.activity_recording_unavailable))
        }
    }
}
