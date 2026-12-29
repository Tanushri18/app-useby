package io.github.tanushri18.useby.ui.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.tanushri18.useby.R
import io.github.tanushri18.useby.data.FoodType
import io.github.tanushri18.useby.data.StorageLocation
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@get:DrawableRes
val FoodType.drawing: Int
    get() = when (this) {
        FoodType.MILK -> R.drawable.food_milk
        FoodType.YOGURT -> R.drawable.food_yogurt
        FoodType.EGGS -> R.drawable.food_eggs
        FoodType.GREENS -> R.drawable.food_greens
        FoodType.FROZEN -> R.drawable.food_frozen
        FoodType.PASTA -> R.drawable.food_pasta
        FoodType.JAR -> R.drawable.food_jar
        FoodType.BOX -> R.drawable.food_box
    }

@get:StringRes
val StorageLocation.label: Int
    get() = when (this) {
        StorageLocation.FRIDGE -> R.string.fridge
        StorageLocation.FREEZER -> R.string.freezer
        StorageLocation.CUPBOARD -> R.string.cupboard
    }

fun LocalDate.readable(): String = format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

/** The green shelf wall behind the status bar at the top of every screen. */
@Composable
fun ShelfWall(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

@Composable
fun ShelfBoard(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(10.dp)
            .background(MaterialTheme.colorScheme.tertiary),
    )
}

/** Title row on the shelf wall: large for the main tabs, smaller next to a back button. */
@Composable
fun WallTitle(title: String, onBack: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) WallButton(R.drawable.ic_back, stringResource(R.string.back), onBack)
        Text(
            text = title,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
            style = with(MaterialTheme.typography) { if (onBack == null) headlineLarge else titleLarge },
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        actions()
    }
}

@Composable
fun WallButton(@DrawableRes icon: Int, description: String, onClick: () -> Unit) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = Color.White.copy(alpha = 0.14f),
            contentColor = Color.White,
        ),
    ) {
        Icon(painterResource(icon), contentDescription = description)
    }
}

/** The Material default is grey on grey, which looks disabled on this background. */
@Composable
fun SecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
        border = BorderStroke(1.5.dp, color),
        content = content,
    )
}

/** A drawing on an otherwise empty shelf, with one ticket. */
@Composable
fun SingleItemShelf(@DrawableRes drawing: Int, ticket: String) {
    Image(
        painter = painterResource(drawing),
        contentDescription = null,
        modifier = Modifier
            .padding(top = 8.dp)
            .size(width = 107.dp, height = 124.dp),
    )
    ShelfBoard()
    Text(
        text = ticket,
        modifier = Modifier
            .padding(bottom = 20.dp)
            .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(3.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSecondary,
    )
}

@Composable
fun Message(title: String, body: String, modifier: Modifier = Modifier, actions: @Composable ColumnScope.() -> Unit = {}) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        actions()
    }
}
