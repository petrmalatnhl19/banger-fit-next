package cz.banger.fit.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cz.banger.fit.domain.SampleActivityJournal

@Composable
fun AppShell(
    destination: ShellDestination,
    appearance: ShellAppearance,
    onNavigate: (ShellDestination) -> Unit,
    onAppearance: (ShellAppearance) -> Unit,
) {
    var portrait by rememberSaveable { mutableStateOf(true) }
    var journal by remember { mutableStateOf(SampleActivityJournal()) }
    Scaffold(
        modifier = Modifier.background(MaterialTheme.colorScheme.background).safeDrawingPadding(),
        topBar = { ShellHeader(destination == ShellDestination.SETTINGS, onNavigate) },
        bottomBar = { ShellNavigation(destination, onNavigate) },
    ) { padding ->
        val scrollState = key(destination) { rememberScrollState() }
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(scrollState).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().testTag("page_${destination.name}"),
                verticalArrangement = Arrangement.spacedBy(destination.pageSpacing()),
            ) {
                if (destination != ShellDestination.HOME) {
                    Text(
                        text = stringResource(destination.heading),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = stringResource(destination.description),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                when (destination) {
                    ShellDestination.HOME -> HomeDashboard(journal.entries.size, portrait, onNavigate)
                    ShellDestination.ACTIVITIES -> ActivitiesPanel(journal.canAdd) { kind ->
                        journal = journal.add(kind)
                        onNavigate(ShellDestination.INSIGHTS)
                    }
                    ShellDestination.SETTINGS -> AppearancePanel(appearance, onAppearance, portrait) {
                        portrait = it
                    }
                    ShellDestination.PLAN -> PlanPanel(onNavigate)
                    ShellDestination.COACH -> CoachPanel(portrait, onNavigate)
                    ShellDestination.INSIGHTS -> InsightsPanel(
                        journal = journal,
                        onRemove = { index -> journal = journal.remove(index) },
                        onNavigate = onNavigate,
                    )
                }
            }
        }
    }
}

@Composable
private fun ShellHeader(inSettings: Boolean, onNavigate: (ShellDestination) -> Unit) {
    val compact = LocalDensity.current.fontScale > MAX_BALANCED_FONT_SCALE
    val appName = stringResource(R.string.foundation_title)
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f).testTag("foundation_title"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!compact) {
                PreviewGlyph(R.drawable.banger_brand, Modifier.size(36.dp))
            }
            Column(Modifier.weight(1f)) {
                if (!compact) {
                    Text(text = appName, style = MaterialTheme.typography.titleMedium)
                }
                val status = stringResource(R.string.preview_status)
                Text(
                    text = status,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.testTag("preview_header_status").semantics {
                        if (compact) contentDescription = "$appName, $status"
                    },
                )
            }
        }
        TextButton(
            onClick = { onNavigate(ShellDestination.SETTINGS) },
            modifier = Modifier.testTag("nav_SETTINGS").semantics { selected = inSettings },
            colors = if (inSettings) {
                ButtonDefaults.filledTonalButtonColors()
            } else {
                ButtonDefaults.textButtonColors()
            },
        ) {
            Text(stringResource(R.string.nav_settings))
        }
    }
}

private fun ShellDestination.pageSpacing() = if (this == ShellDestination.HOME) 6.dp else 10.dp
