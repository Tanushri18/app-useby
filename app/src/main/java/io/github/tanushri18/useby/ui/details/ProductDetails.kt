package io.github.tanushri18.useby.ui.details

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.github.tanushri18.useby.R
import io.github.tanushri18.useby.data.FoodType
import io.github.tanushri18.useby.data.Nutrition
import io.github.tanushri18.useby.data.Product
import io.github.tanushri18.useby.ui.common.ShelfBoard
import io.github.tanushri18.useby.ui.common.Ticket
import io.github.tanushri18.useby.ui.common.drawing
import io.github.tanushri18.useby.ui.common.useByText
import java.text.NumberFormat

/** The product photo standing on the shelf. The drawing stands in until, or unless, a photo loads. */
@Composable
fun ProductOnShelf(imageUrl: String?, foodType: FoodType, daysLeft: Int?) {
    var photoLoaded by remember(imageUrl) { mutableStateOf(false) }
    Box(Modifier.height(200.dp), contentAlignment = Alignment.BottomCenter) {
        if (!photoLoaded) {
            Image(
                painter = painterResource(foodType.drawing),
                contentDescription = null,
                modifier = Modifier.size(width = 172.dp, height = 200.dp),
            )
        }
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                onSuccess = { photoLoaded = true },
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    .background(if (photoLoaded) Color.White else Color.Transparent)
                    .padding(8.dp),
            )
        }
    }
    ShelfBoard()
    if (daysLeft != null) {
        Ticket(useByText(daysLeft), daysLeft, style = MaterialTheme.typography.headlineSmall)
    }
    Spacer(Modifier.height(20.dp))
}

@Composable
fun ProductName(name: String, product: Product?) {
    Column {
        Text(
            text = name,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
        )
        val subtitle = listOfNotNull(product?.brand, product?.packageSize).joinToString()
        if (subtitle.isNotEmpty()) {
            Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        product?.description?.takeIf { it != name }?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
    }
}

/** Everything known about the product. Sections without data are left out. */
@Composable
fun ProductFacts(product: Product) {
    if (product.allergens != null || product.traces != null) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            product.allergens?.let { Fact(stringResource(R.string.allergens), it) }
            product.traces?.let { Fact(stringResource(R.string.traces), it) }
        }
    }
    if (product.nutriScore != null || product.novaGroup != null) Scores(product)
    NutritionTable(product.nutrition)
    product.ingredients?.let {
        Section(stringResource(R.string.ingredients)) { Text(it, style = MaterialTheme.typography.bodyLarge) }
    }
    Section(stringResource(R.string.about_product)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            product.servingSize?.let { Fact(stringResource(R.string.serving_size), it) }
            product.labels?.let { Fact(stringResource(R.string.labels), it) }
            product.categories?.let { Fact(stringResource(R.string.categories), it) }
            Fact(stringResource(R.string.barcode), product.barcode)
        }
    }
    Text(
        text = stringResource(R.string.data_credit),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
fun Fact(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        content()
    }
}

@Composable
private fun Scores(product: Product) {
    Section(stringResource(R.string.scores)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            product.nutriScore?.let {
                Score(it.uppercase(), stringResource(R.string.nutri_score), stringResource(R.string.nutri_score_meaning))
            }
            product.novaGroup?.let {
                val meaning = when (it) {
                    1 -> R.string.nova_1
                    2 -> R.string.nova_2
                    3 -> R.string.nova_3
                    else -> R.string.nova_4
                }
                Score(it.toString(), stringResource(R.string.processing), stringResource(meaning))
            }
        }
    }
}

@Composable
private fun Score(value: String, title: String, meaning: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(meaning, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun NutritionTable(nutrition: Nutrition) {
    val number = remember { NumberFormat.getInstance().apply { maximumFractionDigits = 2 } }
    val rows = listOfNotNull(
        nutrition.energyKcal?.let { R.string.energy to stringResource(R.string.kcal_value, number.format(it)) },
    ) + listOf(
        R.string.fat to nutrition.fat,
        R.string.saturated_fat to nutrition.saturatedFat,
        R.string.carbohydrates to nutrition.carbohydrates,
        R.string.sugars to nutrition.sugars,
        R.string.fibre to nutrition.fibre,
        R.string.protein to nutrition.protein,
        R.string.salt to nutrition.salt,
    ).mapNotNull { (label, grams) ->
        grams?.let { label to stringResource(R.string.grams_value, number.format(it)) }
    }
    if (rows.isEmpty()) return
    Section(stringResource(R.string.nutrition)) {
        Column {
            rows.forEach { (label, value) ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                ) {
                    Text(stringResource(label), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    Text(value, style = MaterialTheme.typography.titleMedium)
                }
                HorizontalDivider()
            }
        }
    }
}
