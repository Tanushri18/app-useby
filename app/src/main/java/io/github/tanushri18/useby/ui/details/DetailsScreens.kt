package io.github.tanushri18.useby.ui.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tanushri18.useby.R
import io.github.tanushri18.useby.data.FoodType
import io.github.tanushri18.useby.data.ItemStatus
import io.github.tanushri18.useby.data.LookupResult
import io.github.tanushri18.useby.data.daysLeft
import io.github.tanushri18.useby.ui.common.Message
import io.github.tanushri18.useby.ui.common.SecondaryButton
import io.github.tanushri18.useby.ui.common.ShelfWall
import io.github.tanushri18.useby.ui.common.WallButton
import io.github.tanushri18.useby.ui.common.WallTitle
import io.github.tanushri18.useby.ui.common.label
import io.github.tanushri18.useby.ui.common.readable
import io.github.tanushri18.useby.ui.common.rememberToday

/** Something already in the pantry. */
@Composable
fun ItemScreen(
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onFinished: (ItemStatus, String) -> Unit,
    viewModel: ItemViewModel = hiltViewModel(),
) {
    val details by viewModel.details.collectAsStateWithLifecycle()
    val (item, product) = details ?: return Surface(Modifier.fillMaxSize()) {}
    DetailsLayout(
        header = {
            WallTitle("", onBack) { WallButton(R.drawable.ic_edit, stringResource(R.string.edit_item), onEdit) }
            ProductOnShelf(product?.imageUrl, item.foodType, item.daysLeft(rememberToday()))
        },
        actions = {
            SecondaryButton(
                onClick = { viewModel.finish(ItemStatus.WASTED) { onFinished(ItemStatus.WASTED, item.name) } },
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
            ) { Text(stringResource(R.string.threw_it_away)) }
            Button(
                onClick = { viewModel.finish(ItemStatus.USED) { onFinished(ItemStatus.USED, item.name) } },
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
            ) { Text(stringResource(R.string.used_it)) }
        },
    ) {
        ProductName(item.name, product)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Fact(stringResource(R.string.use_by), item.useBy.readable(), Modifier.weight(1f))
            Fact(stringResource(R.string.kept_in), stringResource(item.location.label), Modifier.weight(1f))
            Fact(stringResource(R.string.quantity), item.quantity.toString(), Modifier.weight(1f))
        }
        if (product != null) ProductFacts(product)
    }
}

/** What a barcode lookup found, before it is added to the pantry. */
@Composable
fun ProductScreen(
    onBack: () -> Unit,
    onAdd: (barcode: String) -> Unit,
    viewModel: ProductViewModel = hiltViewModel(),
) {
    val result by viewModel.result.collectAsStateWithLifecycle()
    when (val lookup = result) {
        null -> StatusLayout(onBack) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 80.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator()
                Text(stringResource(R.string.looking_up))
            }
        }
        is LookupResult.Found -> {
            val product = lookup.product
            DetailsLayout(
                header = {
                    WallTitle("", onBack)
                    ProductOnShelf(product.imageUrl, FoodType.guess(product.name, product.categories), daysLeft = null)
                },
                actions = {
                    Button(onClick = { onAdd(viewModel.barcode) }, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) {
                        Text(stringResource(R.string.add_to_pantry))
                    }
                },
            ) {
                ProductName(product.name.ifEmpty { product.barcode }, product)
                ProductFacts(product)
            }
        }
        LookupResult.NotFound -> StatusLayout(onBack) {
            Message(
                title = stringResource(R.string.not_found_title),
                body = stringResource(R.string.not_found_message, viewModel.barcode),
            ) {
                Button(onClick = { onAdd(viewModel.barcode) }) { Text(stringResource(R.string.add_by_hand)) }
            }
        }
        LookupResult.Failed -> StatusLayout(onBack) {
            Message(
                title = stringResource(R.string.lookup_failed_title),
                body = stringResource(R.string.lookup_failed_message),
            ) {
                Button(onClick = viewModel::lookUp) { Text(stringResource(R.string.try_again)) }
                SecondaryButton(onClick = { onAdd(viewModel.barcode) }) { Text(stringResource(R.string.add_by_hand)) }
            }
        }
    }
}

@Composable
private fun StatusLayout(onBack: () -> Unit, content: @Composable () -> Unit) {
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            ShelfWall { WallTitle("", onBack) }
            content()
        }
    }
}

@Composable
private fun DetailsLayout(
    header: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit,
    content: @Composable () -> Unit,
) {
    Surface(Modifier.fillMaxSize()) {
        Column {
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                ShelfWall { header() }
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) { content() }
            }
            Row(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) { actions() }
        }
    }
}
