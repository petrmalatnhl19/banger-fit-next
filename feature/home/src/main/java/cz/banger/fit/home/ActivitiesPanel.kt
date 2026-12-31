package cz.banger.fit.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalDensity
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
        ActivityCategory.entries.forEach { category ->
            ActivityCategoryCard(
                category = category,
                selected = category == selected,
                canAdd = canAdd,
                onSelect = { selectedName = category.name },
                onAdd = { onAddSample(category.kind) },
            )
        }
    }
    PreviewNotice()
}

@Composable
private fun ActivityCategoryCard(
    category: ActivityCategory,
    selected: Boolean,
    canAdd: Boolean,
    onSelect: () -> Unit,
    onAdd: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = BangerShapes.card,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) colors.primaryContainer else colors.surface,
            contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface,
        ),
    ) {
        ActivityCategoryRow(category, selected, onSelect)
        if (selected) {
            HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), color = colors.outline)
            ActivityCategoryDetail(category, canAdd, onAdd)
        }
    }
}

@Composable
private fun ActivityCategoryRow(
    category: ActivityCategory,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val largeText = LocalDensity.current.fontScale > MAX_BALANCED_FONT_SCALE
    Row(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = 68.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .testTag("activity_type_${category.name}")
            .padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Image(
            painter = painterResource(category.artwork),
            contentDescription = null,
            modifier = Modifier.size(if (largeText) 40.dp else 56.dp)
                .clip(if (largeText) BangerShapes.compactArtwork else BangerShapes.artwork),
            contentScale = ContentScale.Fit,
        )
        Text(
            text = stringResource(category.label),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        RadioButton(selected = selected, onClick = null)
    }
}

@Composable
private fun ActivityCategoryDetail(category: ActivityCategory, canAdd: Boolean, onAdd: () -> Unit) {
    val detail = remember { BringIntoViewRequester() }
    LaunchedEffect(category) { detail.bringIntoView() }
    Column(
        modifier = Modifier.fillMaxWidth().bringIntoViewRequester(detail)
            .testTag("activity_detail_${category.name}").padding(12.dp),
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
