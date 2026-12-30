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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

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
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, colors.outline),
        colors = CardDefaults.cardColors(containerColor = colors.primaryContainer),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (portrait) CoachIntroduction() else CoachGreeting(Modifier.fillMaxWidth())
            Text(
                text = stringResource(R.string.coach_unavailable_body),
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
            onClick = { onNavigate(ShellDestination.PLAN) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("coach_open_plan"),
        ) {
            Text(stringResource(R.string.coach_open_plan))
        }
        OutlinedButton(
            onClick = { onNavigate(ShellDestination.HOME) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("coach_return_home"),
        ) {
            Text(stringResource(R.string.nav_home))
        }
    }
}

@Composable
private fun CoachIntroduction() {
    if (LocalDensity.current.fontScale > 1f) {
        CoachPortrait(Modifier.size(72.dp))
        CoachGreeting(Modifier.fillMaxWidth())
        return
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CoachPortrait(Modifier.size(92.dp))
        CoachGreeting(Modifier.weight(1f))
    }
}

@Composable
private fun CoachGreeting(modifier: Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(R.string.coach_question),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = stringResource(R.string.coach_unavailable_title),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            style = MaterialTheme.typography.bodyMedium,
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
