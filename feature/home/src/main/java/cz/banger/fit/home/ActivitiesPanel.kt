package cz.banger.fit.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import cz.banger.fit.domain.ActivityKind

internal enum class ActivityCategory(
    val kind: ActivityKind,
    val label: Int,
    val description: Int,
    val icon: Int,
) {
    WALK(ActivityKind.WALK, R.string.activity_walk, R.string.activity_walk_description, R.drawable.banger_walk),
    RUN(ActivityKind.RUN, R.string.activity_run, R.string.activity_run_description, R.drawable.banger_run),
    EXERCISE(
        ActivityKind.EXERCISE,
        R.string.activity_exercise,
        R.string.activity_exercise_description,
        R.drawable.banger_exercise,
    ),
    OTHER(ActivityKind.OTHER, R.string.activity_other, R.string.activity_other_description, R.drawable.banger_other),
}

@Composable
internal fun ActivitiesPanel(canAdd: Boolean, onAddSample: (ActivityKind) -> Unit) {
    var selectedName by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = ActivityCategory.entries.firstOrNull { it.name == selectedName }
    Column(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.activity_type), style = MaterialTheme.typography.titleMedium)
        ActivityCategory.entries.forEach { category ->
            ActivityCategoryRow(category, category == selected) { selectedName = category.name }
        }
    }
    selected?.let { category -> ActivityCategoryDetail(category, canAdd) { onAddSample(category.kind) } }
    PreviewNotice()
}

@Composable
private fun ActivityCategoryRow(
    category: ActivityCategory,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(if (selected) colors.primaryContainer else colors.surface)
            .border(1.dp, if (selected) colors.primary else colors.outline, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .testTag("activity_type_${category.name}")
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier.size(36.dp).background(
                if (selected) colors.surfaceVariant else colors.primaryContainer,
                RoundedCornerShape(12.dp),
            ),
            contentAlignment = Alignment.Center,
        ) {
            PreviewGlyph(category.icon, Modifier.size(24.dp))
        }
        Text(
            text = stringResource(category.label),
            style = MaterialTheme.typography.bodyLarge,
            color = if (selected) colors.onPrimaryContainer else colors.onSurface,
            modifier = Modifier.weight(1f),
        )
        RadioButton(selected = selected, onClick = null)
    }
}

@Composable
private fun ActivityCategoryDetail(category: ActivityCategory, canAdd: Boolean, onAdd: () -> Unit) {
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
            Text(stringResource(R.string.sample_journal_notice))
            if (!canAdd) {
                Text(stringResource(R.string.sample_journal_full))
            }
            Button(
                onClick = onAdd,
                enabled = canAdd,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("add_sample_activity"),
            ) {
                Text(stringResource(R.string.sample_add))
            }
        }
    }
}
