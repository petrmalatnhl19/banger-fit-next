package cz.banger.fit.home

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

private const val WIDE_HOME = 528
private const val HERO_TEXT_WIDTH = 0.59f
private const val HERO_SHADE = 0.94f

@Composable
internal fun HomeDashboard(entryCount: Int, portrait: Boolean, onNavigate: (ShellDestination) -> Unit) {
    HomeDay { onNavigate(ShellDestination.ACTIVITIES) }
    JournalShortcut(entryCount) { onNavigate(ShellDestination.INSIGHTS) }
    HomeShortcut(
        ShellDestination.COACH,
        stringResource(R.string.coach_shortcut),
        "open_coach",
        showPortrait = portrait,
    ) {
        onNavigate(ShellDestination.COACH)
    }
    HomeShortcut(ShellDestination.PLAN, stringResource(R.string.plan_shortcut), "open_plan") {
        onNavigate(ShellDestination.PLAN)
    }
    PreviewNotice()
}

@Composable
private fun JournalShortcut(entryCount: Int, onClick: () -> Unit) {
    if (entryCount == 0) {
        TextButton(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("open_insights"),
        ) {
            Text(stringResource(R.string.plan_history_action))
        }
    } else {
        HomeShortcut(
            destination = ShellDestination.INSIGHTS,
            description = stringResource(R.string.journal_count, entryCount),
            tag = "open_insights",
            onClick = onClick,
        )
    }
}

@Composable
private fun HomeDay(onMovement: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= WIDE_HOME.dp && LocalDensity.current.fontScale <= 1f) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) { HomePanorama(compact = true) }
                Box(Modifier.weight(2f)) { DayChoices(onMovement) }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HomePanorama()
                DayChoices(onMovement)
            }
        }
    }
}

@Composable
private fun HomePanorama(compact: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = BangerShapes.hero,
        border = BorderStroke(1.dp, colors.outline),
        colors = CardDefaults.cardColors(containerColor = colors.primaryContainer),
    ) {
        Box(Modifier.fillMaxWidth().heightIn(min = if (compact) 108.dp else 124.dp)) {
            Image(
                painter = painterResource(R.drawable.banger_motion_art),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
            )
            val sky = colors.primaryContainer
            val shade = sky.copy(alpha = HERO_SHADE)
            val clear = sky.copy(alpha = 0f)
            val enlarged = compact || LocalDensity.current.fontScale > 1f
            val fade = if (enlarged) {
                listOf(sky, shade, sky.copy(alpha = 0.84f))
            } else {
                listOf(sky, shade, sky.copy(alpha = 0.74f), clear, clear)
            }
            Box(Modifier.matchParentSize().background(Brush.horizontalGradient(fade)))
            Column(
                modifier = Modifier.align(Alignment.CenterStart)
                    .fillMaxWidth(if (enlarged) 1f else HERO_TEXT_WIDTH)
                    .padding(if (compact) 10.dp else 16.dp),
            ) {
                Text(
                    text = stringResource(R.string.home_greeting),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primary,
                )
                Text(
                    text = stringResource(R.string.home_heading),
                    style = if (compact) {
                        MaterialTheme.typography.headlineSmall
                    } else {
                        MaterialTheme.typography.headlineLarge
                    },
                    color = colors.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun HomeShortcut(
    destination: ShellDestination,
    description: String,
    tag: String,
    showPortrait: Boolean = false,
    onClick: () -> Unit,
) {
    val palette = MaterialTheme.colorScheme
    val coach = destination == ShellDestination.COACH
    val start = if (coach) palette.primaryContainer else palette.surfaceVariant
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag(tag),
        shape = BangerShapes.card,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(start, palette.surface),
                    ),
                )
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (showPortrait) {
                CoachPortrait(Modifier.size(48.dp))
            } else {
                Box(
                    modifier = Modifier.size(40.dp).background(palette.primaryContainer, BangerShapes.artwork),
                    contentAlignment = Alignment.Center,
                ) {
                    PreviewGlyph(destinationGlyph(destination), Modifier.size(24.dp), palette.primary)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(destination.shortcutTitle()), style = MaterialTheme.typography.titleMedium)
                Text(
                    description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            PreviewGlyph(R.drawable.banger_chevron, Modifier.size(20.dp))
        }
    }
}

@StringRes
private fun ShellDestination.shortcutTitle(): Int =
    if (this == ShellDestination.INSIGHTS) R.string.insights_shortcut else label
