package cz.banger.fit.home

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource

@Composable
internal fun PreviewGlyph(
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
) {
    Icon(
        painter = painterResource(icon),
        contentDescription = null,
        modifier = modifier,
        tint = tint,
    )
}

@DrawableRes
internal fun destinationGlyph(destination: ShellDestination): Int =
    when (destination) {
        ShellDestination.HOME -> R.drawable.banger_home
        ShellDestination.PLAN -> R.drawable.banger_calendar
        ShellDestination.COACH -> R.drawable.banger_coach
        ShellDestination.ACTIVITIES -> R.drawable.banger_run
        ShellDestination.INSIGHTS -> R.drawable.banger_chart
        ShellDestination.SETTINGS -> R.drawable.banger_settings
    }
