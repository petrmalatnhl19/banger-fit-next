package cz.banger.fit.home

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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

internal const val MAX_BALANCED_FONT_SCALE = 1.3f
private const val COMPACT_TABS_PER_ROW = 3
private const val WIDE_TAB_WIDTH = 112
private const val MIN_BALANCED_NAV_WIDTH = 300

@Composable
internal fun ShellNavigation(
    current: ShellDestination,
    onNavigate: (ShellDestination) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val compact =
                maxWidth < MIN_BALANCED_NAV_WIDTH.dp || LocalDensity.current.fontScale > MAX_BALANCED_FONT_SCALE
            val tabs = ShellDestination.entries.filter { it != ShellDestination.SETTINGS }
            val wrapTabs = compact && maxWidth < WIDE_TAB_WIDTH.dp * tabs.size
            Column(Modifier.fillMaxWidth().selectableGroup()) {
                tabs.chunked(if (wrapTabs) COMPACT_TABS_PER_ROW else tabs.size).forEach { group ->
                    NavigationRow(group, current, compact, onNavigate)
                }
            }
        }
    }
}

@Composable
private fun NavigationRow(
    tabs: List<ShellDestination>,
    current: ShellDestination,
    compact: Boolean,
    onNavigate: (ShellDestination) -> Unit,
) {
    Row(Modifier.fillMaxWidth()) {
        tabs.forEach { destination ->
            ShellNavigationItem(destination, destination == current, Modifier.weight(1f), compact) {
                onNavigate(destination)
            }
        }
    }
}

@Composable
private fun ShellNavigationItem(
    destination: ShellDestination,
    selected: Boolean,
    modifier: Modifier,
    compact: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val panel = if (compact && selected) colors.primaryContainer else colors.surface
    Column(
        modifier =
            modifier.heightIn(min = 48.dp)
                .background(panel, RoundedCornerShape(18.dp))
                .selectable(selected = selected, onClick = onClick, role = Role.Tab)
                .testTag("nav_${destination.name}")
                .padding(horizontal = 2.dp, vertical = if (compact) 2.dp else 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        if (!compact) NavigationGlyph(destination, selected)
        Text(
            text = stringResource(destination.label),
            color = navigationLabelColor(destination, selected, compact),
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

@Composable
private fun NavigationGlyph(destination: ShellDestination, selected: Boolean) {
    val colors = MaterialTheme.colorScheme
    val coach = destination == ShellDestination.COACH
    val panel = when {
        selected -> colors.primary
        coach -> colors.primaryContainer
        else -> colors.surface
    }
    val tint = when {
        selected -> colors.onPrimary
        coach -> colors.onPrimaryContainer
        else -> colors.onSurfaceVariant
    }
    Box(
        modifier = Modifier.background(panel, RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        PreviewGlyph(destinationGlyph(destination), Modifier.size(24.dp), tint)
    }
}

@Composable
private fun navigationLabelColor(destination: ShellDestination, selected: Boolean, compact: Boolean) =
    when {
        selected && compact -> MaterialTheme.colorScheme.onPrimaryContainer
        selected || destination == ShellDestination.COACH -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
