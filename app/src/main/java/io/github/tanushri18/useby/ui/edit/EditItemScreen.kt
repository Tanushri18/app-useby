package io.github.tanushri18.useby.ui.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tanushri18.useby.R
import io.github.tanushri18.useby.data.StorageLocation
import io.github.tanushri18.useby.ui.common.SecondaryButton
import io.github.tanushri18.useby.ui.common.ShelfWall
import io.github.tanushri18.useby.ui.common.WallTitle
import io.github.tanushri18.useby.ui.common.label
import io.github.tanushri18.useby.ui.common.readable
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun EditItemScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: EditItemViewModel = hiltViewModel(),
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    var choosingDate by rememberSaveable { mutableStateOf(false) }
    var confirmingDelete by rememberSaveable { mutableStateOf(false) }

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.imePadding()) {
            ShelfWall {
                WallTitle(stringResource(if (viewModel.isNew) R.string.add_item else R.string.edit_item), onBack)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                val nameError = form.showErrors && form.nameMissing
                OutlinedTextField(
                    value = form.name,
                    onValueChange = { viewModel.edit { copy(name = it) } },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.name)) },
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text(stringResource(R.string.name_missing)) }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    singleLine = true,
                )
                Group(stringResource(R.string.use_by_date)) {
                    SecondaryButton(
                        onClick = { choosingDate = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                    ) { Text(form.useBy?.readable() ?: stringResource(R.string.choose_date)) }
                    if (form.showErrors && form.dateMissing) {
                        Text(
                            text = stringResource(R.string.date_missing),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val today = LocalDate.now()
                        listOf(
                            R.string.plus_3_days to today.plusDays(3),
                            R.string.plus_1_week to today.plusWeeks(1),
                            R.string.plus_1_month to today.plusMonths(1),
                        ).forEach { (label, date) ->
                            FilterChip(
                                selected = form.useBy == date,
                                onClick = { viewModel.edit { copy(useBy = date) } },
                                label = { Text(stringResource(label)) },
                            )
                        }
                    }
                }
                Group(stringResource(R.string.kept_in)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StorageLocation.entries.forEach { place ->
                            FilterChip(
                                selected = form.location == place,
                                onClick = { viewModel.edit { copy(chosenLocation = place) } },
                                label = { Text(stringResource(place.label)) },
                            )
                        }
                    }
                }
                Group(stringResource(R.string.quantity)) {
                    Quantity(form.quantity) { viewModel.edit { copy(quantity = it) } }
                }
                if (!viewModel.isNew) {
                    TextButton(onClick = { confirmingDelete = true }) {
                        Text(stringResource(R.string.delete_item), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Button(
                onClick = { viewModel.save(onSaved) },
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
            ) { Text(stringResource(if (viewModel.isNew) R.string.add_to_pantry else R.string.save_changes)) }
        }
    }

    if (choosingDate) {
        UseByDatePicker(
            initial = form.useBy ?: LocalDate.now(),
            onDismiss = { choosingDate = false },
            onChoose = {
                viewModel.edit { copy(useBy = it) }
                choosingDate = false
            },
        )
    }
    if (confirmingDelete) {
        AlertDialog(
            onDismissRequest = { confirmingDelete = false },
            title = { Text(stringResource(R.string.delete_question)) },
            text = { Text(stringResource(R.string.delete_message)) },
            confirmButton = {
                TextButton(onClick = { viewModel.delete(onDeleted) }) {
                    Text(stringResource(R.string.delete_item), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmingDelete = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun Group(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        content()
    }
}

@Composable
private fun Quantity(quantity: Int, onChange: (Int) -> Unit) {
    val less = stringResource(R.string.one_less)
    val more = stringResource(R.string.one_more)
    Row(verticalAlignment = Alignment.CenterVertically) {
        SecondaryButton(
            onClick = { onChange(quantity - 1) },
            enabled = quantity > 1,
            modifier = Modifier.semantics { contentDescription = less },
        ) { Text("−") }
        Text(
            text = quantity.toString(),
            modifier = Modifier.widthIn(min = 64.dp),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        SecondaryButton(
            onClick = { onChange(quantity + 1) },
            modifier = Modifier.semantics { contentDescription = more },
        ) { Text("+") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UseByDatePicker(initial: LocalDate, onDismiss: () -> Unit, onChoose: (LocalDate) -> Unit) {
    // The picker works in UTC midnights, so convert in UTC to keep the same calendar day.
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = state.selectedDateMillis != null,
                onClick = {
                    state.selectedDateMillis?.let {
                        onChoose(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                },
            ) { Text(stringResource(R.string.set_date)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    ) { DatePicker(state) }
}
