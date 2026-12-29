package org.recitelabs.dadalink.feature.log.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import org.recitelabs.dadalink.core.designsystem.component.DadaButton
import org.recitelabs.dadalink.core.designsystem.component.DadaButtonPair
import org.recitelabs.dadalink.core.designsystem.component.DadaButtonStyle
import org.recitelabs.dadalink.core.designsystem.component.DadaCard
import org.recitelabs.dadalink.core.designsystem.component.DadaTextButton
import org.recitelabs.dadalink.core.designsystem.component.RowIcon
import org.recitelabs.dadalink.core.designsystem.icon.DadaIcons
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme
import org.recitelabs.dadalink.core.model.LogEntry
import org.recitelabs.dadalink.core.model.WagesSummary
import org.recitelabs.dadalink.core.ui.DadaScreen
import org.recitelabs.dadalink.core.ui.PhonePreviews
import org.recitelabs.dadalink.core.ui.R as CoreUiR
import org.recitelabs.dadalink.core.ui.shareText
import org.recitelabs.dadalink.feature.log.R
import org.recitelabs.dadalink.feature.log.ShortDate

@Composable
internal fun LogDestination(onBack: () -> Unit, onAdd: () -> Unit, viewModel: LogViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val labels = LogExportLabels(
        header = stringResource(R.string.log_export_header, LocalDate.now().toString()),
        wage = stringResource(R.string.log_kind_wage),
        hours = stringResource(R.string.log_kind_hours),
        incident = stringResource(R.string.log_kind_incident),
        expected = stringResource(R.string.log_expected),
        received = stringResource(R.string.log_received),
        owed = stringResource(R.string.log_wages_owed),
        noRestDay = stringResource(R.string.log_no_rest),
    )
    val shareTitle = stringResource(CoreUiR.string.core_ui_share_with)
    LogScreen(
        state = state,
        onBack = onBack,
        onAdd = onAdd,
        onShare = { entries -> context.shareText(LogExport.format(entries, labels), shareTitle) },
        onDelete = viewModel::delete,
    )
}

/** 06 Private log. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogScreen(
    state: LogUiState,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onShare: (List<LogEntry>) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var confirmShare by remember { mutableStateOf(false) }
    var openEntry by remember { mutableStateOf<LogEntry?>(null) }
    var confirmDelete by remember { mutableStateOf<Long?>(null) }
    val ready = state as? LogUiState.Ready

    DadaScreen(title = stringResource(R.string.log_title), onBack = onBack, modifier = modifier, secure = true) {
        LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 8.dp)) {
            item { WagesCard(ready?.wages ?: WagesSummary.Empty) }
            item { EncryptedNote() }
            if (ready != null && ready.entries.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.log_empty),
                        style = DadaTheme.typography.body,
                        color = DadaTheme.colors.muted,
                        modifier = Modifier.padding(horizontal = DadaTheme.spacing.screen, vertical = 12.dp),
                    )
                }
            }
            items(ready?.entries.orEmpty(), key = { it.id }) { entry -> EntryRow(entry, onOpen = { openEntry = entry }) }
        }
        DadaButtonPair(
            modifier = Modifier.navigationBarsPadding().padding(DadaTheme.spacing.screen),
            first = { DadaButton(stringResource(R.string.log_add), onClick = onAdd, leadingIcon = DadaIcons.Add, modifier = it) },
            second = {
                DadaButton(
                    stringResource(R.string.log_share),
                    onClick = { confirmShare = true },
                    enabled = !ready?.entries.isNullOrEmpty(),
                    style = DadaButtonStyle.Secondary,
                    leadingIcon = DadaIcons.Share,
                    modifier = it,
                )
            },
        )
    }

    openEntry?.let { entry ->
        // The sheet inherits this screen's protection against screenshots.
        ModalBottomSheet(onDismissRequest = { openEntry = null }, containerColor = DadaTheme.colors.ground, shape = DadaTheme.shapes.sheet) {
            EntryDetails(entry, onDelete = { openEntry = null; confirmDelete = entry.id })
        }
    }
    if (confirmShare && ready != null) {
        AlertDialog(
            onDismissRequest = { confirmShare = false },
            title = { Text(stringResource(R.string.log_share_warning_title)) },
            text = { Text(stringResource(R.string.log_share_warning_body)) },
            confirmButton = { DadaTextButton(stringResource(R.string.log_share_confirm), onClick = { confirmShare = false; onShare(ready.entries) }) },
            dismissButton = { DadaTextButton(stringResource(CoreUiR.string.core_ui_cancel), onClick = { confirmShare = false }) },
        )
    }
    confirmDelete?.let { id ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text(stringResource(R.string.log_delete)) },
            text = { Text(stringResource(R.string.log_delete_body)) },
            confirmButton = { DadaTextButton(stringResource(R.string.log_delete), color = DadaTheme.colors.sos, onClick = { confirmDelete = null; onDelete(id) }) },
            dismissButton = { DadaTextButton(stringResource(CoreUiR.string.core_ui_cancel), onClick = { confirmDelete = null }) },
        )
    }
}

@Composable
private fun WagesCard(wages: WagesSummary) {
    val colors = DadaTheme.colors
    val type = DadaTheme.typography
    DadaCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = DadaTheme.spacing.screen),
        containerColor = colors.tint,
        shape = DadaTheme.shapes.cardLarge,
        contentPadding = 20.dp,
    ) {
        val owed = wages.owedByCurrency.filterValues { it > 0 }
        if (owed.isEmpty()) {
            Text(stringResource(R.string.log_wages_none), style = type.title, color = colors.ink)
        } else {
            Text(stringResource(R.string.log_wages_owed), style = type.bodySmall, color = colors.muted)
            owed.forEach { (currency, amount) -> Text("${amount.formatted()} $currency", style = type.display, color = colors.ink) }
            Text(stringResource(R.string.log_wages_basis), style = type.bodySmall, color = colors.muted)
        }
    }
}

@Composable
private fun EncryptedNote() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = DadaTheme.spacing.screen, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(DadaIcons.LockOutline, contentDescription = null, tint = DadaTheme.colors.muted, modifier = Modifier.size(16.dp))
        Text(stringResource(R.string.log_encrypted), style = DadaTheme.typography.caption, color = DadaTheme.colors.muted)
    }
}

/** Like a chat in a messenger: what it is, the day, and the line that matters most. */
@Composable
private fun EntryRow(entry: LogEntry, onOpen: () -> Unit) {
    val colors = DadaTheme.colors
    val type = DadaTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onOpen)
            .heightIn(min = 74.dp)
            .padding(horizontal = DadaTheme.spacing.screen, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        RowIcon(entry.icon())
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(entry.title(), style = type.rowTitle, color = colors.ink, modifier = Modifier.weight(1f).alignByBaseline())
                Text(entry.date.format(ShortDate), style = type.caption, color = colors.muted, modifier = Modifier.alignByBaseline())
            }
            val owed = (entry as? LogEntry.Wage)?.takeIf { it.owed > 0 }
            Text(
                text = if (owed != null) stringResource(R.string.log_wage_owed, "${owed.owed.formatted()} ${owed.currency}") else entry.summary(),
                style = type.bodySmall,
                fontWeight = if (owed != null) FontWeight.Medium else null,
                color = if (owed != null) colors.sosDeep else colors.muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Everything written in one entry, with Delete. Shown in a sheet over the list. */
@Composable
fun EntryDetails(entry: LogEntry, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val colors = DadaTheme.colors
    val type = DadaTheme.typography
    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(entry.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)), style = type.bodySmall, color = colors.muted)
        Text(entry.title(), style = type.headline, color = colors.ink)
        Column(Modifier.padding(vertical = 8.dp)) { entry.facts().forEach { (label, value) -> Fact(label, value) } }
        if (entry.note.isNotBlank()) Text(entry.note, style = type.body, color = colors.ink)
        DadaButton(
            stringResource(R.string.log_delete),
            onClick = onDelete,
            style = DadaButtonStyle.DangerSoft,
            modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
        )
    }
}

private fun LogEntry.icon() = when (this) {
    is LogEntry.Wage -> DadaIcons.WageOutline
    is LogEntry.Hours -> DadaIcons.HoursOutline
    is LogEntry.Incident -> DadaIcons.Warning
}

@Composable
private fun LogEntry.title() = stringResource(
    when (this) {
        is LogEntry.Wage -> R.string.log_kind_wage
        is LogEntry.Hours -> R.string.log_kind_hours
        is LogEntry.Incident -> R.string.log_kind_incident
    },
)

/** The one line for the list: her own words for an incident, the numbers for the rest. */
@Composable
private fun LogEntry.summary(): String = when (this) {
    is LogEntry.Wage -> stringResource(R.string.log_wage_paid, "${received.formatted()} $currency")
    is LogEntry.Hours -> stringResource(R.string.log_hours_line, hoursWorked.plain()) + if (hadRestDay) "" else " · " + stringResource(R.string.log_no_rest)
    is LogEntry.Incident -> note.ifBlank { photos() }
}

/** Label and amount; the amount is empty when the label says it all. */
@Composable
private fun LogEntry.facts(): List<Pair<String, String>> = when (this) {
    is LogEntry.Wage -> listOfNotNull(
        stringResource(R.string.log_expected) to "${expected.formatted()} $currency",
        stringResource(R.string.log_received) to "${received.formatted()} $currency",
        if (owed > 0) stringResource(R.string.log_wages_owed) to "${owed.formatted()} $currency" else null,
    )
    is LogEntry.Hours -> listOfNotNull(
        stringResource(R.string.log_hours) to hoursWorked.plain(),
        if (hadRestDay) null else stringResource(R.string.log_no_rest) to "",
    )
    is LogEntry.Incident -> if (photoIds.isEmpty()) emptyList() else listOf(photos() to "")
}

@Composable
private fun LogEntry.Incident.photos() =
    if (photoIds.isEmpty()) "" else pluralStringResource(R.plurals.log_photos, photoIds.size, photoIds.size)

@Composable
private fun Fact(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, style = DadaTheme.typography.body, color = DadaTheme.colors.muted, modifier = Modifier.weight(1f).alignByBaseline())
        if (value.isNotEmpty()) Text(value, style = DadaTheme.typography.rowTitle, color = DadaTheme.colors.ink, modifier = Modifier.alignByBaseline())
    }
}

private fun Double.plain() = toString().removeSuffix(".0")


internal fun Long.formatted(): String = NumberFormat.getIntegerInstance().format(this)

@PhonePreviews
@Composable
private fun LogPreview() = DadaTheme {
    val entries = listOf(
        LogEntry.Incident(3, LocalDate.of(2026, 10, 20), "Madam took my phone for two days.", listOf("a")),
        LogEntry.Hours(2, LocalDate.of(2026, 10, 18), "", 16.0, false),
        LogEntry.Wage(1, LocalDate.of(2026, 9, 30), "September salary", 1000, 0, "SAR"),
        LogEntry.Wage(4, LocalDate.of(2026, 8, 31), "August salary", 1000, 400, "SAR"),
    )
    LogScreen(LogUiState.Ready(entries, WagesSummary(mapOf("SAR" to 1600L), 2)), {}, {}, {}, {})
}
