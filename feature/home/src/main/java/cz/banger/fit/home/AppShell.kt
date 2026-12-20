package cz.banger.fit.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp

@Composable
fun AppShell(
    destination: ShellDestination,
    appearance: ShellAppearance,
    onNavigate: (ShellDestination) -> Unit,
    onAppearance: (ShellAppearance) -> Unit,
) {
    Scaffold(
        modifier = Modifier.background(MaterialTheme.colorScheme.background).safeDrawingPadding(),
        topBar = { ShellHeader(onNavigate) },
        bottomBar = { ShellNavigation(destination, onNavigate) },
    ) { padding ->
        val scrollState = key(destination) { rememberScrollState() }
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(scrollState).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().testTag("page_${destination.name}"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(destination.heading),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = stringResource(destination.description),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
                when (destination) {
                    ShellDestination.HOME -> HomeDashboard(onNavigate)
                    ShellDestination.ACTIVITIES -> ActivitiesPanel()
                    ShellDestination.SETTINGS -> AppearancePanel(appearance, onAppearance)
                    ShellDestination.PLAN -> PlanPanel(onNavigate)
                    ShellDestination.COACH -> CoachPanel(onNavigate)
                    ShellDestination.INSIGHTS -> InsightsPanel(onNavigate)
                }
            }
        }
    }
}

@Composable
private fun ShellHeader(onNavigate: (ShellDestination) -> Unit) {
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
            Box(
                modifier = Modifier.size(32.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.brand_mark),
                    modifier = Modifier.clearAndSetSemantics {},
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                text = stringResource(R.string.foundation_title),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        TextButton(
            onClick = { onNavigate(ShellDestination.SETTINGS) },
            modifier = Modifier.testTag("nav_SETTINGS"),
        ) {
            Text(stringResource(R.string.nav_settings))
        }
    }
}
