package io.github.tanushri18.useby.ui.insights

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tanushri18.useby.R
import io.github.tanushri18.useby.data.ItemStatus
import io.github.tanushri18.useby.data.PantryItem
import io.github.tanushri18.useby.data.PantryRepository
import io.github.tanushri18.useby.ui.common.Message
import io.github.tanushri18.useby.ui.common.ShelfWall
import io.github.tanushri18.useby.ui.common.WallTitle
import io.github.tanushri18.useby.ui.common.readable
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class InsightsViewModel @Inject constructor(pantry: PantryRepository) : ViewModel() {
    /** Null while loading. */
    val finished: StateFlow<List<PantryItem>?> =
        pantry.finished.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

@Composable
fun InsightsScreen(viewModel: InsightsViewModel = hiltViewModel()) {
    val finished by viewModel.finished.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        ShelfWall { WallTitle(stringResource(R.string.insights_title)) }
        val items = finished ?: return@Column
        if (items.isEmpty()) {
            Message(stringResource(R.string.insights_empty_title), stringResource(R.string.insights_empty_message))
        } else {
            History(items)
        }
    }
}

@Composable
private fun History(items: List<PantryItem>) {
    val used = items.count { it.status == ItemStatus.USED }
    LazyColumn(contentPadding = PaddingValues(20.dp)) {
        item {
            Text(
                text = stringResource(R.string.insights_summary, used, items.size),
                style = MaterialTheme.typography.headlineSmall,
            )
            LinearProgressIndicator(
                progress = { used.toFloat() / items.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .height(12.dp),
                trackColor = MaterialTheme.colorScheme.secondaryContainer,
                drawStopIndicator = {},
            )
            Text(
                text = stringResource(R.string.history),
                modifier = Modifier
                    .padding(top = 8.dp)
                    .semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
        }
        items(items, key = { it.id }) { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(item.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = item.finishedOn?.readable().orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = stringResource(if (item.status == ItemStatus.USED) R.string.used else R.string.thrown_away),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            HorizontalDivider()
        }
    }
}
