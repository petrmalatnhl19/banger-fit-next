package cz.banger.fit.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private const val PORTRAIT_WIDTH_FRACTION = 0.44f
private const val PORTRAIT_BORDER_ALPHA = 0.6f
private const val COACH_TINT_ALPHA = 0.18f

@Composable
internal fun CoachPanel(portrait: Boolean, onNavigate: (ShellDestination) -> Unit) {
    CoachStatusCard(portrait)
    CoachPreviewActions(onNavigate)
    PreviewNotice()
}

@Composable
private fun CoachStatusCard(portrait: Boolean) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth().testTag("coach_inactive_state"),
        shape = BangerShapes.hero,
        border = BorderStroke(1.dp, colors.outline),
        colors = CardDefaults.cardColors(containerColor = colors.primaryContainer),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(colors.primary.copy(alpha = COACH_TINT_ALPHA), colors.primaryContainer, colors.surface),
                    ),
                )
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CoachIntroduction(portrait)
            Text(
                text = stringResource(R.string.coach_unavailable_body),
                color = colors.onSurface,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CoachPreviewActions(onNavigate: (ShellDestination) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = { onNavigate(ShellDestination.ACTIVITIES) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("coach_browse_activities"),
        ) {
            Text(stringResource(R.string.open_activities))
        }
        OutlinedButton(
            onClick = { onNavigate(ShellDestination.PLAN) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("coach_open_plan"),
        ) {
            Text(stringResource(R.string.coach_open_plan))
        }
    }
}

@Composable
private fun CoachIntroduction(portrait: Boolean) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stacked = maxWidth < 252.dp || LocalDensity.current.fontScale > 1f
        if (!portrait) {
            CoachGreeting(Modifier.fillMaxWidth(), centered = true)
        } else if (stacked) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FeaturedPortrait(Modifier.size(88.dp))
                CoachGreeting(Modifier.fillMaxWidth(), centered = true)
            }
        } else {
            val portraitSize = minOf(maxWidth * PORTRAIT_WIDTH_FRACTION, 160.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FeaturedPortrait(Modifier.size(portraitSize))
                CoachGreeting(Modifier.weight(1f), centered = false)
            }
        }
    }
}

@Composable
private fun FeaturedPortrait(modifier: Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    CoachPortrait(modifier.border(1.dp, accent.copy(alpha = PORTRAIT_BORDER_ALPHA), CircleShape).padding(4.dp))
}

@Composable
private fun CoachGreeting(modifier: Modifier, centered: Boolean) {
    val alignment = if (centered) TextAlign.Center else TextAlign.Start
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.home_greeting),
            modifier = Modifier.fillMaxWidth(),
            textAlign = alignment,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.coach_question),
            modifier = Modifier.fillMaxWidth(),
            textAlign = alignment,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Composable
internal fun CoachPortrait(modifier: Modifier) {
    Image(
        painter = painterResource(R.drawable.banger_coach_portrait),
        contentDescription = null,
        modifier = modifier.clip(CircleShape).testTag("coach_portrait"),
        contentScale = ContentScale.Crop,
    )
}
