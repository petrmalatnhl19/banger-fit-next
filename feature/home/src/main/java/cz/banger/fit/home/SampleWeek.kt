package cz.banger.fit.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp

private const val COMPACT_COUNT = 4
private const val LARGE_COUNT = 3
private const val FULL_WIDTH = 372

private data class SampleDay(val name: Int, val shortName: Int, val activity: ActivityCategory?)

private val week = listOf(
    SampleDay(R.string.weekday_0, R.string.weekday_short_0, ActivityCategory.WALK),
    SampleDay(R.string.weekday_1, R.string.weekday_short_1, null),
    SampleDay(R.string.weekday_2, R.string.weekday_short_2, ActivityCategory.EXERCISE),
    SampleDay(R.string.weekday_3, R.string.weekday_short_3, null),
    SampleDay(R.string.weekday_4, R.string.weekday_short_4, ActivityCategory.RUN),
    SampleDay(R.string.weekday_5, R.string.weekday_short_5, ActivityCategory.WALK),
    SampleDay(R.string.weekday_6, R.string.weekday_short_6, null),
)

@Composable
internal fun SampleWeek() {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val count = when {
            LocalDensity.current.fontScale > MAX_BALANCED_FONT_SCALE -> LARGE_COUNT
            maxWidth < FULL_WIDTH.dp -> COMPACT_COUNT
            else -> week.size
        }
        Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            week.indices.toList().chunked(count).forEach { group ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    group.forEach { index ->
                        DayTile(index, selected == index, Modifier.weight(1f)) { selected = index }
                    }
                }
            }
        }
    }
    DayDetail(week[selected])
}

@Composable
private fun DayTile(index: Int, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val day = week[index]
    val colors = MaterialTheme.colorScheme
    val rest = day.activity == null
    val panel = when {
        selected -> colors.primary
        rest -> colors.tertiaryContainer
        else -> colors.surface
    }
    val tint = dayTint(selected, rest)
    val name = stringResource(day.name)
    val activity = stringResource(day.activity?.label ?: R.string.rest_title)
    val summary = stringResource(R.string.week_summary, name, activity)
    Column(
        modifier = modifier.heightIn(min = 52.dp).clip(BangerShapes.control).background(panel)
            .testTag("week_day_$index")
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(day.shortName),
            modifier = Modifier.clearAndSetSemantics { contentDescription = summary },
            color = tint,
            style = MaterialTheme.typography.labelLarge,
        )
        PreviewGlyph(day.activity?.icon ?: R.drawable.banger_rest, Modifier.size(22.dp), tint)
    }
}

@Composable
private fun DayDetail(day: SampleDay) {
    val colors = MaterialTheme.colorScheme
    val category = day.activity
    val accent = if (category == null) colors.tertiaryContainer else colors.primaryContainer
    Row(
        modifier = Modifier.fillMaxWidth().clip(BangerShapes.card)
            .background(Brush.horizontalGradient(listOf(accent, colors.surface))).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (LocalDensity.current.fontScale <= MAX_BALANCED_FONT_SCALE) {
            if (category == null) {
                PreviewGlyph(R.drawable.banger_rest, Modifier.size(56.dp), colors.tertiary)
            } else {
                Image(
                    painter = painterResource(category.artwork),
                    contentDescription = null,
                    modifier = Modifier.size(56.dp).clip(BangerShapes.artwork),
                )
            }
        }
        DayDescription(day, Modifier.weight(1f))
    }
}

@Composable
private fun DayDescription(day: SampleDay, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(day.activity?.label ?: R.string.rest_title)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.week_summary, stringResource(day.name), label),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.testTag("week_detail_${day.activity?.name ?: "REST"}"),
        )
        Text(
            text = stringResource(day.activity?.description ?: R.string.week_rest_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun dayTint(selected: Boolean, rest: Boolean) = when {
    selected -> MaterialTheme.colorScheme.onPrimary
    rest -> MaterialTheme.colorScheme.tertiary
    else -> MaterialTheme.colorScheme.primary
}
