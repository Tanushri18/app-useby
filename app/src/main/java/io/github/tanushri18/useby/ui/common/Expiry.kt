package io.github.tanushri18.useby.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.tanushri18.useby.R
import io.github.tanushri18.useby.data.Urgency
import io.github.tanushri18.useby.data.urgencyOf
import io.github.tanushri18.useby.ui.theme.TicketRed
import java.time.LocalDate

/** Today's date, refreshed whenever the app comes back to the front. */
@Composable
fun rememberToday(): LocalDate {
    var today by remember { mutableStateOf(LocalDate.now()) }
    LifecycleResumeEffect(Unit) {
        today = LocalDate.now()
        onPauseOrDispose {}
    }
    return today
}

@Composable
fun daysLeftText(daysLeft: Int): String = when {
    daysLeft < 0 -> stringResource(R.string.expired)
    daysLeft == 0 -> stringResource(R.string.today)
    daysLeft == 1 -> stringResource(R.string.tomorrow)
    daysLeft < 60 -> pluralStringResource(R.plurals.days, daysLeft, daysLeft)
    daysLeft < 730 -> (daysLeft / 30).let { pluralStringResource(R.plurals.months, it, it) }
    else -> (daysLeft / 365).let { pluralStringResource(R.plurals.years, it, it) }
}

@Composable
fun useByText(daysLeft: Int): String = when {
    daysLeft < 0 -> stringResource(R.string.expired)
    daysLeft == 0 -> stringResource(R.string.use_by_today)
    daysLeft == 1 -> stringResource(R.string.use_by_tomorrow)
    else -> stringResource(R.string.use_within, daysLeftText(daysLeft))
}

/** The shelf-edge ticket. Red means now, yellow means this week, pale means there is time. */
@Composable
fun Ticket(
    text: String,
    daysLeft: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleMedium,
) {
    val (background, content) = when (urgencyOf(daysLeft)) {
        Urgency.NOW -> TicketRed to Color.White
        Urgency.SOON -> MaterialTheme.colorScheme.secondary to MaterialTheme.colorScheme.onSecondary
        Urgency.LATER -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    }
    Text(
        text = text,
        modifier = modifier
            .background(background, RoundedCornerShape(3.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        style = style,
        color = content,
        maxLines = 1,
    )
}
