package cz.banger.fit.home

import android.content.res.AssetManager
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private fun AssetManager.readTerms(name: String): String =
    open("licenses/emoji2/$name.txt").bufferedReader(Charsets.UTF_8).use { it.readText() }

@Composable
internal fun EmojiLicenses() {
    var visible by rememberSaveable { mutableStateOf(false) }
    val title = stringResource(R.string.emoji_license_title)
    TextButton(onClick = { visible = true }, modifier = Modifier.testTag("emoji_licenses")) {
        Text(title)
    }
    if (!visible) return
    val assets = LocalContext.current.assets
    val error = stringResource(R.string.emoji_license_error)
    val terms by produceState(initialValue = "", assets, error) {
        value = withContext(Dispatchers.IO) {
            try {
                assets.readTerms("NOTICE-FlatBuffers") + "\n" + assets.readTerms("LICENSE-Apache-2.0")
            } catch (_: IOException) {
                error
            }
        }
    }
    AlertDialog(
        onDismissRequest = { visible = false },
        title = { Text(title) },
        text = {
            Text(
                text = terms,
                modifier = Modifier.verticalScroll(rememberScrollState()).testTag("emoji_terms"),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            TextButton(onClick = { visible = false }, modifier = Modifier.testTag("emoji_close")) {
                Text(stringResource(R.string.emoji_license_close))
            }
        },
    )
}
