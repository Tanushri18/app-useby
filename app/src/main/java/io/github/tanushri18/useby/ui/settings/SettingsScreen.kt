package io.github.tanushri18.useby.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.tanushri18.useby.BuildConfig
import io.github.tanushri18.useby.R
import io.github.tanushri18.useby.data.OpenFoodFactsApi
import io.github.tanushri18.useby.ui.common.SecondaryButton
import io.github.tanushri18.useby.ui.common.ShelfWall
import io.github.tanushri18.useby.ui.common.WallTitle

@Composable
fun SettingsScreen() {
    val uriHandler = LocalUriHandler.current
    Column(Modifier.fillMaxSize()) {
        ShelfWall { WallTitle(stringResource(R.string.settings_title)) }
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Section(stringResource(R.string.privacy), stringResource(R.string.privacy_message))
            Section(stringResource(R.string.product_data), stringResource(R.string.product_data_message))
            SecondaryButton(onClick = { uriHandler.openUri(OpenFoodFactsApi.BASE_URL) }) {
                Text(stringResource(R.string.open_food_facts_link))
            }
            Text(
                text = stringResource(R.string.version, BuildConfig.VERSION_NAME),
                modifier = Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Section(title: String, body: String) {
    Text(
        text = title,
        modifier = Modifier
            .padding(top = 8.dp)
            .semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
    )
    Text(body, style = MaterialTheme.typography.bodyLarge)
}
