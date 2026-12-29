package org.recitelabs.dadalink.feature.log.add

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.recitelabs.dadalink.core.designsystem.component.DadaAmountField
import org.recitelabs.dadalink.core.designsystem.component.DadaButton
import org.recitelabs.dadalink.core.designsystem.component.DadaButtonStyle
import org.recitelabs.dadalink.core.designsystem.component.DadaCard
import org.recitelabs.dadalink.core.designsystem.component.DadaChip
import org.recitelabs.dadalink.core.designsystem.component.DadaSegments
import org.recitelabs.dadalink.core.designsystem.component.DadaSwitchRow
import org.recitelabs.dadalink.core.designsystem.component.DadaTextButton
import org.recitelabs.dadalink.core.designsystem.component.DadaTextField
import org.recitelabs.dadalink.core.designsystem.component.Segment
import org.recitelabs.dadalink.core.designsystem.icon.DadaIcons
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme
import org.recitelabs.dadalink.core.ui.DadaScreen
import org.recitelabs.dadalink.core.ui.PhonePreviews
import org.recitelabs.dadalink.core.ui.R as CoreUiR
import org.recitelabs.dadalink.feature.log.R
import org.recitelabs.dadalink.feature.log.ShortDate
import org.recitelabs.dadalink.feature.log.add.EntryKind
import org.recitelabs.dadalink.feature.log.list.formatted

private const val MAX_PHOTO_BYTES = 15 * 1024 * 1024

@Composable
internal fun AddLogEntryDestination(onDone: () -> Unit, viewModel: AddLogEntryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(state.isSaved) { if (state.isSaved) onDone() }
    // System photo picker: no storage permission needed, and the app only sees the chosen photo.
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) scope.launch {
            val bytes = withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            }
            if (bytes != null && bytes.size <= MAX_PHOTO_BYTES) viewModel.onAction(AddLogEntryAction.PhotoPicked(bytes))
        }
    }
    AddLogEntryScreen(
        state = state,
        onAction = viewModel::onAction,
        onBack = onDone,
        onAddPhoto = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddLogEntryScreen(
    state: AddLogEntryUiState,
    onAction: (AddLogEntryAction) -> Unit,
    onBack: () -> Unit,
    onAddPhoto: () -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
) {
    var pickingDate by remember { mutableStateOf(false) }
    DadaScreen(title = stringResource(R.string.log_add_title), onBack = onBack, modifier = modifier, secure = true) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = DadaTheme.spacing.screen),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DadaSegments(
                segments = EntryKind.entries.map { Segment(stringResource(it.labelRes()), it.icon()) },
                selectedIndex = state.kind.ordinal,
                onSelect = { onAction(AddLogEntryAction.KindChanged(EntryKind.entries[it])) },
            )
            when (state.kind) {
                EntryKind.WAGE -> WageFields(state, onAction)
                EntryKind.HOURS -> {
                    NumberField(state.hours, R.string.log_hours, EntryField.HOURS in state.invalid, KeyboardType.Decimal) { onAction(AddLogEntryAction.HoursChanged(it)) }
                    DadaSwitchRow(stringResource(R.string.log_rest_day), state.hadRestDay, { onAction(AddLogEntryAction.RestDayChanged(it)) })
                }
                EntryKind.INCIDENT -> {
                    DadaTextField(
                        value = state.description,
                        onValueChange = { onAction(AddLogEntryAction.DescriptionChanged(it)) },
                        label = stringResource(R.string.log_what_happened),
                        singleLine = false,
                        minLines = 4,
                        isError = EntryField.DESCRIPTION in state.invalid,
                    )
                    DadaButton(
                        text = if (state.photoIds.isEmpty()) stringResource(R.string.log_add_photo) else pluralStringResource(R.plurals.log_photo_added, state.photoIds.size, state.photoIds.size),
                        onClick = onAddPhoto,
                        style = DadaButtonStyle.Secondary,
                        leadingIcon = DadaIcons.Photo,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Text(stringResource(R.string.log_date), style = DadaTheme.typography.label, color = DadaTheme.colors.muted, modifier = Modifier.padding(top = 8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DadaChip(stringResource(R.string.log_today), selected = state.date == today, onClick = { onAction(AddLogEntryAction.DateChanged(today)) })
                DadaChip(stringResource(R.string.log_yesterday), selected = state.date == today.minusDays(1), onClick = { onAction(AddLogEntryAction.DateChanged(today.minusDays(1))) })
                DadaChip(
                    text = if (state.date.isBefore(today.minusDays(1))) state.date.format(ShortDate) else stringResource(R.string.log_pick_date),
                    selected = state.date.isBefore(today.minusDays(1)),
                    onClick = { pickingDate = true },
                )
            }
            DadaTextField(value = state.note, onValueChange = { onAction(AddLogEntryAction.NoteChanged(it)) }, label = stringResource(R.string.log_note), singleLine = false, minLines = 2)
            if (state.invalid.isNotEmpty()) Text(stringResource(R.string.log_invalid), style = DadaTheme.typography.bodySmall, color = DadaTheme.colors.sosDeep)
        }
        DadaButton(
            text = stringResource(R.string.log_save),
            onClick = { onAction(AddLogEntryAction.Save) },
            enabled = !state.isSaving,
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(DadaTheme.spacing.screen),
        )
    }
    if (pickingDate) DateDialog(state.date, today, onDismiss = { pickingDate = false }, onPick = { pickingDate = false; onAction(AddLogEntryAction.DateChanged(it)) })
}

/** Two large amounts and, as she types, what is still owed. */
@Composable
private fun WageFields(state: AddLogEntryUiState, onAction: (AddLogEntryAction) -> Unit) {
    val colors = DadaTheme.colors
    val required = stringResource(R.string.log_invalid)
    val expected = state.expected.toLongOrNull() ?: 0
    // An empty "received" is saved as nothing received, so it counts that way here too.
    val received = state.received.toLongOrNull() ?: 0
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DadaCard(modifier = Modifier.fillMaxWidth(), shape = DadaTheme.shapes.cardLarge, contentPadding = 0.dp) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                DadaAmountField(
                    value = state.expected,
                    onValueChange = { onAction(AddLogEntryAction.ExpectedChanged(it)) },
                    label = stringResource(R.string.log_expected),
                    currency = state.currency,
                    isError = EntryField.EXPECTED in state.invalid,
                    errorText = required,
                )
                HorizontalDivider(color = colors.line)
                DadaAmountField(
                    value = state.received,
                    onValueChange = { onAction(AddLogEntryAction.ReceivedChanged(it)) },
                    label = stringResource(R.string.log_received),
                    currency = state.currency,
                    isError = EntryField.RECEIVED in state.invalid,
                    errorText = required,
                    imeAction = ImeAction.Done,
                )
            }
            AnimatedVisibility(visible = expected > 0) { WageResult(expected, received, state.currency) }
        }
        CurrencyChips(state.currency) { onAction(AddLogEntryAction.CurrencyChanged(it)) }
    }
}

@Composable
private fun WageResult(expected: Long, received: Long, currency: String) {
    val colors = DadaTheme.colors
    val owed = (expected - received).coerceAtLeast(0)
    val background by animateColorAsState(if (owed > 0) colors.sosTint else colors.safeTint, label = "owed")
    val content = if (owed > 0) colors.sosDeep else colors.safeDeep
    Row(
        modifier = Modifier.fillMaxWidth().background(background).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(if (owed > 0) DadaIcons.Warning else DadaIcons.Check, contentDescription = null, tint = content, modifier = Modifier.size(20.dp))
        Text(
            if (owed > 0) stringResource(R.string.log_wage_owed, "${owed.formatted()} $currency") else stringResource(R.string.log_wage_paid, "${received.formatted()} $currency"),
            style = DadaTheme.typography.titleSmall,
            color = content,
        )
    }
}

/** Tapping replaces typing a three-letter code. */
@Composable
private fun CurrencyChips(selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.log_currency), style = DadaTheme.typography.label, color = DadaTheme.colors.muted)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CURRENCIES.forEach { code -> DadaChip(code, selected = code == selected, onClick = { onSelect(code) }) }
        }
    }
}

/** The countries DadaLink covers, and US dollars, which some employers in Lebanon pay in. */
private val CURRENCIES = listOf("SAR", "AED", "KWD", "QAR", "LBP", "JOD", "USD")

@Composable
private fun NumberField(value: String, label: Int, isError: Boolean, type: KeyboardType = KeyboardType.Number, onChange: (String) -> Unit) {
    DadaTextField(value = value, onValueChange = onChange, label = stringResource(label), isError = isError, keyboardOptions = KeyboardOptions(keyboardType = type))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateDialog(initial: LocalDate, today: LocalDate, onDismiss: () -> Unit, onPick: (LocalDate) -> Unit) {
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initial.utcMillis(),
        // The log is about what already happened.
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= today.utcMillis()
            override fun isSelectableYear(year: Int) = year <= today.year
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            DadaTextButton(stringResource(CoreUiR.string.core_ui_save), onClick = {
                pickerState.selectedDateMillis?.let { onPick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) } ?: onDismiss()
            })
        },
        dismissButton = { DadaTextButton(stringResource(CoreUiR.string.core_ui_cancel), onClick = onDismiss) },
    ) { DatePicker(state = pickerState) }
}

private fun LocalDate.utcMillis() = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun EntryKind.labelRes() = when (this) {
    EntryKind.WAGE -> R.string.log_kind_wage
    EntryKind.HOURS -> R.string.log_kind_hours
    EntryKind.INCIDENT -> R.string.log_kind_incident
}

private fun EntryKind.icon() = when (this) {
    EntryKind.WAGE -> DadaIcons.WageOutline
    EntryKind.HOURS -> DadaIcons.HoursOutline
    EntryKind.INCIDENT -> DadaIcons.Warning
}

@PhonePreviews
@Composable
private fun AddEntryPreview() = DadaTheme {
    AddLogEntryScreen(AddLogEntryUiState(date = LocalDate.of(2026, 10, 31), expected = "1000", received = "0"), {}, {}, {}, today = LocalDate.of(2026, 10, 31))
}
