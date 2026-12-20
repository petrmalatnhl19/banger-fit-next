package cz.banger.fit.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private const val GLYPH_INSET_FRACTION = 0.25f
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
    val color =
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier =
            modifier.selectable(selected = selected, onClick = onClick, role = Role.Tab)
                .testTag("nav_${destination.name}")
                .padding(horizontal = 2.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier.background(
                if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                RoundedCornerShape(16.dp),
            ).padding(horizontal = 10.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            NavigationGlyph(destination, selected)
        }
        Text(
            text = stringResource(destination.label),
            color = color,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

@Composable
private fun NavigationGlyph(
    destination: ShellDestination,
    selected: Boolean,
) {
    val color =
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.size(24.dp)) {
        val stroke = 2.dp.toPx()
        val center = size.width / 2
        val edge = size.width * GLYPH_INSET_FRACTION
        val right = size.width - edge
        val bottom = size.height - edge
        when (destination) {
            ShellDestination.HOME -> {
                drawLine(color, Offset(edge, center), Offset(center, edge), stroke)
                drawLine(color, Offset(center, edge), Offset(right, center), stroke)
                drawLine(color, Offset(edge, center), Offset(edge, bottom), stroke)
                drawLine(color, Offset(edge, bottom), Offset(right, bottom), stroke)
                drawLine(color, Offset(right, center), Offset(right, bottom), stroke)
            }
            ShellDestination.PLAN -> {
                drawRect(color, Offset(edge, edge), Size(center, center), style = Stroke(stroke))
                drawLine(color, Offset(edge, center), Offset(right, center), stroke)
            }
            ShellDestination.COACH -> drawCircle(color, center - edge / 2, style = Stroke(stroke))
            ShellDestination.ACTIVITIES -> {
                drawLine(color, Offset(edge, center), Offset(right, center), stroke)
                drawLine(color, Offset(center, edge), Offset(center, bottom), stroke)
            }
            ShellDestination.INSIGHTS -> {
                drawLine(color, Offset(edge, bottom), Offset(edge, center), stroke)
                drawLine(color, Offset(center, bottom), Offset(center, edge), stroke)
                drawLine(color, Offset(right, bottom), Offset(right, center), stroke)
            }
            ShellDestination.SETTINGS -> drawCircle(color, edge, style = Stroke(stroke))
        }
    }
}
