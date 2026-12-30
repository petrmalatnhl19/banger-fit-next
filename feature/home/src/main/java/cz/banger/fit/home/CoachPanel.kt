package cz.banger.fit.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
internal fun CoachPanel(onNavigate: (ShellDestination) -> Unit) {
    CoachStatusCard()
    CoachPreviewActions(onNavigate)
    PreviewNotice()
}

@Composable
private fun CoachStatusCard() {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth().testTag("coach_inactive_state"),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, colors.outline),
        colors = CardDefaults.cardColors(containerColor = colors.primaryContainer),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(colors.primaryContainer, colors.surface)))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier.size(56.dp).background(
                    colors.primary,
                    RoundedCornerShape(20.dp),
                ),
                contentAlignment = Alignment.Center,
            ) {
                PreviewGlyph(R.drawable.banger_coach, Modifier.size(32.dp), colors.onPrimary)
            }
            Text(
                text = stringResource(R.string.coach_question),
                color = colors.onPrimaryContainer,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.coach_unavailable_title),
                color = colors.onPrimaryContainer,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.coach_unavailable_body),
                color = colors.onPrimaryContainer,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.coach_future_body),
                color = colors.onPrimaryContainer,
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
            onClick = { onNavigate(ShellDestination.HOME) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("coach_return_home"),
        ) {
            Text(stringResource(R.string.nav_home))
        }
    }
}
