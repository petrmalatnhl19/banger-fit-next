package cz.banger.fit.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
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

private const val MAX_BALANCED_FONT_SCALE = 1.3f
private const val MIN_BALANCED_NAV_WIDTH = 300

@Composable
internal fun ShellNavigation(
    current: ShellDestination,
    onNavigate: (ShellDestination) -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val balanced =
                maxWidth >= MIN_BALANCED_NAV_WIDTH.dp && LocalDensity.current.fontScale <= MAX_BALANCED_FONT_SCALE
            val rowModifier =
                if (balanced) {
                    Modifier.fillMaxWidth()
                } else {
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                }
            Row(
                modifier = rowModifier.selectableGroup(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                ShellDestination.entries.filter { it != ShellDestination.SETTINGS }.forEach { destination ->
                    val itemModifier = if (balanced) Modifier.weight(1f) else Modifier.widthIn(min = 64.dp)
                    ShellNavigationItem(destination, destination == current, itemModifier) { onNavigate(destination) }
                }
            }
        }
    }
}

@Composable
private fun ShellNavigationItem(
    destination: ShellDestination,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val labelColor = if (selected) colors.primary else colors.onSurfaceVariant
    Column(
        modifier =
            modifier.heightIn(min = 48.dp)
                .selectable(selected = selected, onClick = onClick, role = Role.Tab)
                .testTag("nav_${destination.name}")
                .padding(horizontal = 2.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        NavigationGlyph(destination, selected)
        Text(
            text = stringResource(destination.label),
            color = labelColor,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

@Composable
private fun NavigationGlyph(destination: ShellDestination, selected: Boolean) {
    val colors = MaterialTheme.colorScheme
    val isCoach = destination == ShellDestination.COACH
    val coachSelected = isCoach && selected
    val pillColor = if (coachSelected) {
        colors.primary
    } else if (selected) {
        colors.primaryContainer
    } else {
        colors.surface
    }
    val glyphColor = if (coachSelected) {
        colors.onPrimary
    } else if (selected) {
        colors.onPrimaryContainer
    } else if (isCoach) {
        colors.primary
    } else {
        colors.onSurfaceVariant
    }
    val pillShape = RoundedCornerShape(16.dp)
    val coachOutline = if (isCoach && !selected) {
        Modifier.border(1.dp, colors.primary, pillShape)
    } else {
        Modifier
    }
    Box(
        modifier = Modifier.background(pillColor, pillShape)
            .then(coachOutline)
            .padding(horizontal = 10.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        PreviewGlyph(destinationGlyph(destination), Modifier.size(24.dp), glyphColor)
    }
}
