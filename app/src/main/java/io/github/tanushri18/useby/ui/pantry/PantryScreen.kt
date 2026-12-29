package io.github.tanushri18.useby.ui.pantry

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.tanushri18.useby.R
import io.github.tanushri18.useby.data.FoodType
import io.github.tanushri18.useby.data.PantryItem
import io.github.tanushri18.useby.data.StorageLocation
import io.github.tanushri18.useby.data.daysLeft
import io.github.tanushri18.useby.data.splitByShelf
import io.github.tanushri18.useby.ui.common.Message
import io.github.tanushri18.useby.ui.common.ShelfBoard
import io.github.tanushri18.useby.ui.common.ShelfWall
import io.github.tanushri18.useby.ui.common.SingleItemShelf
import io.github.tanushri18.useby.ui.common.Ticket
import io.github.tanushri18.useby.ui.common.WallButton
import io.github.tanushri18.useby.ui.common.WallTitle
import io.github.tanushri18.useby.ui.common.daysLeftText
import io.github.tanushri18.useby.ui.common.drawing
import io.github.tanushri18.useby.ui.common.label
import io.github.tanushri18.useby.ui.common.rememberToday
import io.github.tanushri18.useby.ui.theme.UseByTheme
import java.time.LocalDate

private val ShelfItemHeight = 124.dp

@Composable
fun PantryScreen(
    state: PantryUiState,
    snackbar: SnackbarHostState,
    onSearch: (String) -> Unit,
    onShowLocation: (StorageLocation?) -> Unit,
    onOpenItem: (Long) -> Unit,
    onScan: () -> Unit,
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onScan,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(painterResource(R.drawable.ic_scan), contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text(stringResource(R.string.scan), style = MaterialTheme.typography.titleMedium)
            }
        },
    ) { innerPadding ->
        val today = rememberToday()
        val (shelf, later) = remember(state.items, today) { state.items.splitByShelf(today) }
        // Room for the last row to scroll clear of the Scan button.
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            item(key = "shelf") { Shelf(state, shelf, today, onSearch, onOpenItem) }
            when {
                state.loading -> Unit
                state.total == 0 -> item(key = "empty") {
                    Message(
                        title = stringResource(R.string.pantry_empty_title),
                        body = stringResource(R.string.pantry_empty_message),
                    )
                }
                else -> {
                    item(key = "filters") { Filters(state, onShowLocation) }
                    if (state.items.isEmpty()) {
                        item(key = "no matches") {
                            Text(stringResource(R.string.no_matches), modifier = Modifier.padding(20.dp))
                        }
                    }
                    if (later.isNotEmpty()) {
                        item(key = "later") {
                            Text(
                                text = stringResource(R.string.later),
                                modifier = Modifier
                                    .padding(start = 20.dp, top = 8.dp)
                                    .semantics { heading() },
                                style = MaterialTheme.typography.titleLarge,
                            )
                        }
                    }
                    items(later, key = { it.id }) { item ->
                        LaterRow(item, today, onClick = { onOpenItem(item.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun Shelf(
    state: PantryUiState,
    items: List<PantryItem>,
    today: LocalDate,
    onSearch: (String) -> Unit,
    onOpenItem: (Long) -> Unit,
) {
    var searching by rememberSaveable { mutableStateOf(false) }
    ShelfWall {
        WallTitle(stringResource(R.string.pantry_title)) {
            if (searching) {
                WallButton(R.drawable.ic_close, stringResource(R.string.close_search)) {
                    searching = false
                    onSearch("")
                }
            } else if (state.total > 0) {
                WallButton(R.drawable.ic_search, stringResource(R.string.search)) { searching = true }
            }
        }
        if (searching) SearchField(state.query, onSearch)
        if (state.total > 0) {
            Text(
                text = if (items.isEmpty()) {
                    stringResource(R.string.nothing_this_week)
                } else {
                    pluralStringResource(R.plurals.use_this_week, items.size, items.size)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        when {
            state.loading -> Spacer(Modifier.height(ShelfItemHeight))
            items.isNotEmpty() -> ShelfItems(items, today, onOpenItem)
            else -> SingleItemShelf(
                drawing = R.drawable.ic_empty_jar,
                ticket = stringResource(if (state.total == 0) R.string.pantry_empty_ticket else R.string.all_clear),
            )
        }
    }
}

@Composable
private fun SearchField(query: String, onSearch: (String) -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    OutlinedTextField(
        value = query,
        onValueChange = onSearch,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
            .focusRequester(focus),
        placeholder = { Text(stringResource(R.string.search)) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        ),
    )
}

@Composable
private fun ShelfItems(items: List<PantryItem>, today: LocalDate, onOpenItem: (Long) -> Unit) {
    Box(Modifier.padding(bottom = 16.dp)) {
        ShelfBoard(Modifier.padding(top = ShelfItemHeight))
        LazyRow(contentPadding = PaddingValues(horizontal = 14.dp)) {
            items(items, key = { it.id }) { item ->
                Column(
                    modifier = Modifier
                        .width(117.dp)
                        .clickable(role = Role.Button) { onOpenItem(item.id) }
                        .padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        painter = painterResource(item.foodType.drawing),
                        contentDescription = null,
                        modifier = Modifier.size(width = 107.dp, height = ShelfItemHeight),
                    )
                    Spacer(Modifier.height(8.dp))
                    val daysLeft = item.daysLeft(today)
                    Ticket(daysLeftText(daysLeft), daysLeft)
                    Text(
                        text = item.name,
                        modifier = Modifier.padding(top = 6.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun Filters(state: PantryUiState, onShowLocation: (StorageLocation?) -> Unit) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = state.location == null,
            onClick = { onShowLocation(null) },
            label = { Text(stringResource(R.string.filter_all, state.total)) },
        )
        StorageLocation.entries.forEach { place ->
            FilterChip(
                selected = state.location == place,
                onClick = { onShowLocation(place) },
                label = {
                    Text(stringResource(R.string.filter_count, stringResource(place.label), state.counts[place] ?: 0))
                },
            )
        }
    }
}

@Composable
private fun LaterRow(item: PantryItem, today: LocalDate, onClick: () -> Unit) {
    Column(
        Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 52.dp)
                    .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(painterResource(item.foodType.drawing), contentDescription = null, Modifier.height(42.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.location_and_quantity, stringResource(item.location.label), item.quantity),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(daysLeftText(item.daysLeft(today)), style = MaterialTheme.typography.titleMedium)
        }
        HorizontalDivider()
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PantryScreenPreview() {
    val today = LocalDate.now()
    fun item(id: Long, name: String, type: FoodType, days: Long) =
        PantryItem(id, null, name, today.plusDays(days), 1, type.usualLocation, type, addedOn = today)

    val items = listOf(
        item(1, "Milk", FoodType.MILK, 1),
        item(2, "Spinach", FoodType.GREENS, 3),
        item(3, "Cherry yogurt", FoodType.YOGURT, 5),
        item(4, "Eggs", FoodType.EGGS, 12),
        item(5, "Tomato passata", FoodType.JAR, 100),
    )
    UseByTheme {
        PantryScreen(
            state = PantryUiState(
                loading = false,
                items = items,
                total = items.size,
                counts = items.groupingBy { it.location }.eachCount(),
            ),
            snackbar = SnackbarHostState(),
            onSearch = {},
            onShowLocation = {},
            onOpenItem = {},
            onScan = {},
        )
    }
}
