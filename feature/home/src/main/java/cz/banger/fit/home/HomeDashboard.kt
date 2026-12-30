package cz.banger.fit.home

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

private const val DARK_SKY_THRESHOLD = 0.5f
private const val HORIZON_TINT = 0.12f

@Composable
internal fun HomeDashboard(onNavigate: (ShellDestination) -> Unit) {
    HomeActivitiesCard { onNavigate(ShellDestination.ACTIVITIES) }
    HomeShortcut(ShellDestination.COACH, R.string.coach_shortcut, "open_coach") {
        onNavigate(ShellDestination.COACH)
    }
    HomeShortcut(ShellDestination.PLAN, R.string.plan_shortcut, "open_plan") {
        onNavigate(ShellDestination.PLAN)
    }
    HomeShortcut(ShellDestination.INSIGHTS, R.string.insights_shortcut, "open_insights") {
        onNavigate(ShellDestination.INSIGHTS)
    }
    PreviewNotice()
}

@Composable
private fun HomeActivitiesCard(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, colors.outline),
        colors = CardDefaults.cardColors(containerColor = colors.primaryContainer),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(colors.primaryContainer, colors.surfaceVariant))),
        ) {
            Box(Modifier.fillMaxWidth().height(92.dp)) {
                Image(
                    painter = painterResource(R.drawable.banger_motion_art),
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.FillBounds,
                )
                val sky = if (colors.background.luminance() < DARK_SKY_THRESHOLD) {
                    colors.background
                } else {
                    colors.surface
                }
                val fade = listOf(sky, sky.copy(alpha = HORIZON_TINT), colors.primaryContainer)
                Box(Modifier.matchParentSize().background(Brush.verticalGradient(fade)))
            }
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    stringResource(R.string.preview_title),
                    color = colors.onPrimaryContainer,
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    stringResource(R.string.preview_description),
                    color = colors.onSurface,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("open_activities"),
                ) {
                    Text(stringResource(R.string.open_activities))
                }
            }
        }
    }
}

@Composable
private fun HomeShortcut(
    destination: ShellDestination,
    @StringRes description: Int,
    tag: String,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag(tag),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surface),
                    ),
                )
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.size(40.dp).background(
                    MaterialTheme.colorScheme.primaryContainer,
                    RoundedCornerShape(14.dp),
                ),
                contentAlignment = Alignment.Center,
            ) {
                PreviewGlyph(destinationGlyph(destination), Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(destination.label), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            PreviewGlyph(R.drawable.banger_chevron, Modifier.size(20.dp))
        }
    }
}
