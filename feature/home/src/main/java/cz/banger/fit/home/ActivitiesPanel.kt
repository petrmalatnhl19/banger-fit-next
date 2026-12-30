package cz.banger.fit.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import cz.banger.fit.domain.ActivityKind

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
            if (category == selected) {
                ActivityCategoryDetail(category, canAdd) { onAddSample(category.kind) }
            }
        }
    }
    PreviewNotice()
}

@Composable
private fun ActivityCategoryRow(
    category: ActivityCategory,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(shape)
            .background(if (selected) colors.primaryContainer else colors.surface)
            .border(1.dp, if (selected) colors.primary else colors.outline, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .testTag("activity_type_${category.name}")
            .padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(
            painter = painterResource(category.artwork),
            contentDescription = null,
            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)),
            contentScale = ContentScale.Crop,
        )
        Text(
            text = stringResource(category.label),
            style = MaterialTheme.typography.titleMedium,
            color = if (selected) colors.onPrimaryContainer else colors.onSurface,
            modifier = Modifier.weight(1f),
        )
        RadioButton(selected = selected, onClick = null)
    }
}

@Composable
private fun ActivityCategoryDetail(category: ActivityCategory, canAdd: Boolean, onAdd: () -> Unit) {
    val detail = remember { BringIntoViewRequester() }
    LaunchedEffect(category) { detail.bringIntoView() }
    Card(
        modifier = Modifier.fillMaxWidth().bringIntoViewRequester(detail)
            .testTag("activity_detail_${category.name}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(category.description), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(R.string.sample_journal_notice), style = MaterialTheme.typography.bodyMedium)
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
