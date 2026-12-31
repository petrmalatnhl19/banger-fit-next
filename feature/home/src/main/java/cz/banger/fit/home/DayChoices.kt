package cz.banger.fit.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private const val CHOICE_BORDER_ALPHA = 0.45f
private const val PAIR_WIDTH = 272

@Composable
internal fun DayChoices(onMovement: () -> Unit) {
    var showRest by remember { mutableStateOf(false) }
    val rest = { showRest = true }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val spacing = Arrangement.spacedBy(10.dp)
        if (maxWidth >= PAIR_WIDTH.dp && LocalDensity.current.fontScale <= 1f) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = spacing) {
                MovementChoice(Modifier.weight(1f), onMovement)
                RestChoice(Modifier.weight(1f), rest)
            }
        } else {
            Column(verticalArrangement = spacing) {
                MovementChoice(Modifier.fillMaxWidth(), onMovement)
                RestChoice(Modifier.fillMaxWidth(), rest)
            }
        }
    }
    if (showRest) {
        RestDialog { showRest = false }
    }
}

@Composable
private fun MovementChoice(modifier: Modifier, onClick: () -> Unit) {
    ChoiceCard(
        modifier.testTag("open_activities"),
        R.drawable.banger_stride,
        R.string.preview_title,
        R.string.preview_description,
        onClick,
    )
}

@Composable
private fun RestChoice(modifier: Modifier, onClick: () -> Unit) {
    ChoiceCard(
        modifier.testTag("open_rest"),
        R.drawable.banger_lotus,
        R.string.rest_title,
        R.string.rest_hint,
        onClick,
    )
}

@Composable
private fun ChoiceCard(
    modifier: Modifier,
    @DrawableRes icon: Int,
    @StringRes title: Int,
    @StringRes hint: Int,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val rest = icon == R.drawable.banger_lotus
    val panel = if (rest) colors.tertiaryContainer else colors.primaryContainer
    val accent = if (rest) colors.tertiary else colors.primary
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = BangerShapes.summary,
        border = BorderStroke(1.dp, accent.copy(alpha = CHOICE_BORDER_ALPHA)),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.linearGradient(listOf(panel, panel, colors.surface)))
                .heightIn(min = 104.dp).padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            PreviewGlyph(icon, Modifier.size(width = 108.dp, height = 40.dp), accent)
            Text(
                stringResource(title),
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                stringResource(hint),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun RestDialog(onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(R.string.rest_title)) },
        text = { Text(stringResource(R.string.rest_message), modifier = Modifier.testTag("rest_message")) },
        confirmButton = {
            TextButton(onClick = onClose, modifier = Modifier.testTag("rest_close")) {
                Text(stringResource(R.string.rest_close))
            }
        },
    )
}
