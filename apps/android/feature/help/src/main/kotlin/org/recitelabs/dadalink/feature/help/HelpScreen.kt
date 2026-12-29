package org.recitelabs.dadalink.feature.help

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.recitelabs.dadalink.core.designsystem.component.CallButton
import org.recitelabs.dadalink.core.designsystem.component.CircleIconButton
import org.recitelabs.dadalink.core.designsystem.component.DadaCard
import org.recitelabs.dadalink.core.designsystem.component.DadaChip
import org.recitelabs.dadalink.core.designsystem.component.DadaIconRow
import org.recitelabs.dadalink.core.designsystem.component.SectionHeader
import org.recitelabs.dadalink.core.designsystem.icon.DadaIcons
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme
import org.recitelabs.dadalink.core.model.Country
import org.recitelabs.dadalink.core.model.HelpContact
import org.recitelabs.dadalink.core.model.HelpContactKind
import org.recitelabs.dadalink.core.model.HelpDirectory
import org.recitelabs.dadalink.core.ui.DadaScreen
import org.recitelabs.dadalink.core.ui.PhonePreviews
import org.recitelabs.dadalink.core.ui.R as CoreUiR
import org.recitelabs.dadalink.core.ui.copyToClipboard
import org.recitelabs.dadalink.core.ui.dial
import org.recitelabs.dadalink.core.ui.localizedName

@Composable
internal fun HelpDestination(onBack: (() -> Unit)?, viewModel: HelpViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val copiedLabel = stringResource(CoreUiR.string.core_ui_copied)
    HelpScreen(
        state = state,
        onBack = onBack,
        onSelectCountry = viewModel::selectCountry,
        onCall = { context.dial(it) },
        onCopy = { context.copyToClipboard(copiedLabel, it) },
    )
}

/** Localised title of a synced directory group. */
internal fun HelpContactKind.titleRes(): Int = when (this) {
    HelpContactKind.EMERGENCY -> R.string.help_group_emergency
    HelpContactKind.EMBASSY -> R.string.help_group_embassy
    HelpContactKind.LABOUR -> R.string.help_group_labour
    HelpContactKind.SUPPORT -> R.string.help_group_support
    HelpContactKind.HEALTH -> R.string.help_group_health
    HelpContactKind.LEGAL -> R.string.help_group_legal
    HelpContactKind.RETURNEE -> R.string.help_group_returnee
    HelpContactKind.OTHER -> R.string.help_group_other
}

/** 03 Help numbers: per-country directory, synced from the server and stored on the phone; works offline. */
@Composable
fun HelpScreen(
    state: HelpUiState,
    onBack: (() -> Unit)?,
    onSelectCountry: (Country) -> Unit,
    onCall: (String) -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    DadaScreen(title = stringResource(R.string.help_title), onBack = onBack, modifier = modifier) {
        val ready = state as? HelpUiState.Ready ?: return@DadaScreen
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = DadaTheme.spacing.screen, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ready.countries.forEach { country ->
                DadaChip(text = country.localizedName(), selected = country == ready.country, onClick = { onSelectCountry(country) })
            }
        }
        val directory = ready.directory
        if (directory == null) {
            Text(
                stringResource(R.string.help_no_directory),
                style = DadaTheme.typography.body,
                color = DadaTheme.colors.muted,
                modifier = Modifier.padding(DadaTheme.spacing.screen),
            )
            return@DadaScreen
        }
        DirectoryList(directory, onCall, onCopy)
    }
}

@Composable
private fun DirectoryList(directory: HelpDirectory, onCall: (String) -> Unit, onCopy: (String) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp)) {
        item { EmergencyCard(directory.emergency, onCall) }
        directory.sections.forEach { section ->
            item(key = "h-" + (section.group?.name ?: section.title)) {
                SectionHeader(section.group?.let { stringResource(it.titleRes()) } ?: section.title)
            }
            items(section.contacts, key = { it.id }) { contact -> ContactRow(contact, section.group, onCall, onCopy) }
        }
        item {
            Column(Modifier.padding(horizontal = DadaTheme.spacing.screen, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                directory.lastReviewed?.let {
                    Text(stringResource(R.string.help_last_checked, it), style = DadaTheme.typography.caption, color = DadaTheme.colors.muted)
                }
                Text(stringResource(R.string.help_unverified_note), style = DadaTheme.typography.caption, color = DadaTheme.colors.muted)
            }
        }
    }
}

@Composable
private fun EmergencyCard(contact: HelpContact, onCall: (String) -> Unit) {
    val colors = DadaTheme.colors
    val type = DadaTheme.typography
    DadaCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = DadaTheme.spacing.screen),
        containerColor = colors.sosTint,
        shape = DadaTheme.shapes.cardLarge,
        contentPadding = 20.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.help_emergency), style = type.label, color = colors.sosDeep)
                Text(contact.phone ?: stringResource(CoreUiR.string.core_ui_number_pending), style = type.display, color = colors.ink)
                if (contact.description.isNotBlank()) Text(contact.description, style = type.bodySmall, color = colors.ink)
                if (contact.phone != null && !contact.verified) Text(stringResource(CoreUiR.string.core_ui_unverified), style = type.bodySmall, color = colors.ink)
            }
            contact.phone?.let { number ->
                CircleIconButton(
                    icon = DadaIcons.Call,
                    contentDescription = stringResource(R.string.help_call_number, number),
                    onClick = { onCall(number) },
                    containerColor = colors.sos,
                    contentColor = colors.onSos,
                    size = 64.dp,
                )
            }
        }
    }
}

@Composable
private fun ContactRow(contact: HelpContact, group: HelpContactKind?, onCall: (String) -> Unit, onCopy: (String) -> Unit) {
    val colors = DadaTheme.colors
    val type = DadaTheme.typography
    val number = contact.phone
    DadaIconRow(
        title = contact.name,
        subtitle = contact.description.takeIf(String::isNotBlank),
        icon = (group ?: contact.kind).icon(),
        onClick = number?.let { { onCopy(it) } },
        onClickLabel = number?.let { stringResource(R.string.help_copy_number, it) },
        below = {
            if (number == null) {
                Text(stringResource(CoreUiR.string.core_ui_number_pending), style = type.bodySmall, color = colors.muted)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(number, style = type.bodySmall, fontWeight = FontWeight.Medium, color = colors.ink)
                    Icon(DadaIcons.Copy, contentDescription = null, tint = colors.muted, modifier = Modifier.size(14.dp))
                }
                if (!contact.verified) Text(stringResource(CoreUiR.string.core_ui_unverified), style = type.caption, color = colors.muted)
            }
        },
        trailing = number?.let { { CallButton(stringResource(R.string.help_call_number, it), onClick = { onCall(it) }) } },
    )
}

private fun HelpContactKind.icon(): ImageVector = when (this) {
    HelpContactKind.EMERGENCY -> DadaIcons.Emergency
    HelpContactKind.EMBASSY -> DadaIcons.Embassy
    HelpContactKind.LABOUR -> DadaIcons.Work
    HelpContactKind.HEALTH -> DadaIcons.HealthOutline
    HelpContactKind.LEGAL -> DadaIcons.RightsOutline
    HelpContactKind.RETURNEE -> DadaIcons.HomeOutline
    HelpContactKind.SUPPORT, HelpContactKind.OTHER -> DadaIcons.CallOutline
}

@PhonePreviews
@Composable
private fun HelpPreview() = DadaTheme {
    HelpScreen(
        state = HelpUiState.Ready(
            Country.SAUDI_ARABIA,
            listOf(Country.SAUDI_ARABIA, Country.UAE, Country.LEBANON),
            HelpDirectory(
                Country.SAUDI_ARABIA,
                HelpContact("emergency", "Emergency — police, ambulance, fire", "Free, 24 hours", "911", "24/7", true),
                listOf(
                    org.recitelabs.dadalink.core.model.HelpSection(
                        "Ethiopian embassy",
                        listOf(HelpContact("embassy-riyadh", "Ethiopian Embassy, Riyadh", "Passport, documents", null, null, false)),
                    ),
                ),
                "2026-10",
            ),
        ),
        onBack = {}, onSelectCountry = {}, onCall = {}, onCopy = {},
    )
}
