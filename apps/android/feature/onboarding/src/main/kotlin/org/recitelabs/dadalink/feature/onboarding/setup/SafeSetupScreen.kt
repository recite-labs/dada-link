package org.recitelabs.dadalink.feature.onboarding.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.recitelabs.dadalink.core.designsystem.component.DadaButton
import org.recitelabs.dadalink.core.designsystem.component.DadaChoiceRow
import org.recitelabs.dadalink.core.designsystem.component.DadaSwitchRow
import org.recitelabs.dadalink.core.designsystem.component.DadaTextField
import org.recitelabs.dadalink.core.designsystem.component.PinInputField
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme
import org.recitelabs.dadalink.core.domain.safety.PinPolicy
import org.recitelabs.dadalink.core.domain.safety.TrustedContactValidator.Problem
import org.recitelabs.dadalink.core.model.DisguiseMode
import org.recitelabs.dadalink.core.ui.DadaScreen
import org.recitelabs.dadalink.core.ui.PhonePreviews
import org.recitelabs.dadalink.feature.onboarding.R

@Composable
internal fun SafeSetupDestination(
    onBack: () -> Unit,
    onComplete: () -> Unit,
    viewModel: SafeSetupViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isComplete) { if (state.isComplete) onComplete() }
    SafeSetupScreen(state = state, onAction = viewModel::onAction, onBack = onBack)
}

/** 00b Safe setup: PIN, disguise, trusted contact, notification privacy. */
@Composable
fun SafeSetupScreen(
    state: SafeSetupUiState,
    onAction: (SafeSetupAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DadaScreen(title = stringResource(R.string.onboarding_setup_title), onBack = onBack, modifier = modifier, secure = true) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DadaTheme.spacing.screen),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Text(stringResource(R.string.onboarding_setup_intro), style = DadaTheme.typography.body, color = DadaTheme.colors.muted)
            DadaTextField(
                value = state.nickname,
                onValueChange = { onAction(SafeSetupAction.NicknameChanged(it)) },
                label = stringResource(R.string.onboarding_nickname),
                placeholder = stringResource(R.string.onboarding_nickname_hint),
            )

            Section(step = 1, title = stringResource(R.string.onboarding_pin_title), body = stringResource(R.string.onboarding_pin_body)) {
                PinInputField(
                    value = state.pin,
                    onValueChange = { onAction(SafeSetupAction.PinChanged(it)) },
                    contentDescription = stringResource(R.string.onboarding_pin_description),
                    isError = state.pinError != null,
                )
                state.pinError?.let { ErrorText(stringResource(it.messageRes())) }
            }

            Section(step = 2, title = stringResource(R.string.onboarding_disguise_title)) {
                DisguiseOptions(selected = state.disguise, onSelect = { onAction(SafeSetupAction.DisguiseChanged(it)) })
            }

            Section(step = 3, title = stringResource(R.string.onboarding_contact_title), body = stringResource(R.string.onboarding_contact_body)) {
                TrustedContactFields(
                    ContactForm(
                        name = state.contactName,
                        relation = state.contactRelation,
                        phone = state.contactPhone,
                        telegram = state.contactTelegram,
                        problems = state.contactProblems,
                        onName = { onAction(SafeSetupAction.ContactNameChanged(it)) },
                        onRelation = { onAction(SafeSetupAction.ContactRelationChanged(it)) },
                        onPhone = { onAction(SafeSetupAction.ContactPhoneChanged(it)) },
                        onTelegram = { onAction(SafeSetupAction.ContactTelegramChanged(it)) },
                    ),
                )
            }

            DadaSwitchRow(
                title = stringResource(R.string.onboarding_hide_notifications),
                subtitle = stringResource(R.string.onboarding_hide_notifications_body),
                checked = state.hideNotificationContent,
                onCheckedChange = { onAction(SafeSetupAction.HideNotificationsChanged(it)) },
            )
            Spacer(Modifier.height(8.dp))
        }
        DadaButton(
            text = stringResource(R.string.onboarding_finish),
            onClick = { onAction(SafeSetupAction.Submit) },
            enabled = !state.isSaving && state.pin.length == PinPolicy.LENGTH,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(DadaTheme.spacing.screen),
        )
    }
}

@Composable
internal fun DisguiseOptions(selected: DisguiseMode, onSelect: (DisguiseMode) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf(
            Triple(DisguiseMode.CALCULATOR, R.string.onboarding_disguise_calculator, R.string.onboarding_disguise_calculator_body),
            Triple(DisguiseMode.NOTES, R.string.onboarding_disguise_notes, R.string.onboarding_disguise_notes_body),
            Triple(DisguiseMode.NONE, R.string.onboarding_disguise_none, R.string.onboarding_disguise_none_body),
        ).forEach { (mode, title, body) ->
            DadaChoiceRow(title = stringResource(title), subtitle = stringResource(body), selected = selected == mode, onClick = { onSelect(mode) })
        }
    }
}

/** Values + callbacks for the trusted-contact form, shared by setup and settings. */
class ContactForm(
    val name: String,
    val relation: String,
    val phone: String,
    val telegram: String,
    val problems: Set<Problem>,
    val onName: (String) -> Unit,
    val onRelation: (String) -> Unit,
    val onPhone: (String) -> Unit,
    val onTelegram: (String) -> Unit,
)

@Composable
internal fun TrustedContactFields(form: ContactForm) {
    val problems = form.problems
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DadaTextField(
            value = form.name,
            onValueChange = form.onName,
            label = stringResource(R.string.onboarding_contact_name),
            isError = Problem.NAME_MISSING in problems,
            supportingText = if (Problem.NAME_MISSING in problems) stringResource(R.string.onboarding_contact_error_name) else null,
        )
        DadaTextField(value = form.relation, onValueChange = form.onRelation, label = stringResource(R.string.onboarding_contact_relation))
        DadaTextField(
            value = form.phone,
            onValueChange = form.onPhone,
            label = stringResource(R.string.onboarding_contact_phone),
            placeholder = "+251 …",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            isError = Problem.PHONE_INVALID in problems || Problem.NO_CHANNEL in problems,
            supportingText = when {
                Problem.PHONE_INVALID in problems -> stringResource(R.string.onboarding_contact_error_phone)
                Problem.NO_CHANNEL in problems -> stringResource(R.string.onboarding_contact_error_channel)
                else -> null
            },
        )
        DadaTextField(
            value = form.telegram,
            onValueChange = form.onTelegram,
            label = stringResource(R.string.onboarding_contact_telegram),
            placeholder = "@",
            isError = Problem.TELEGRAM_INVALID in problems,
            supportingText = if (Problem.TELEGRAM_INVALID in problems) stringResource(R.string.onboarding_contact_error_telegram) else null,
        )
    }
}

/** Title, one line of why, then the controls. [step] numbers it during setup only. */
@Composable
internal fun Section(title: String, body: String? = null, step: Int? = null, content: @Composable ColumnScope.() -> Unit) {
    val colors = DadaTheme.colors
    val type = DadaTheme.typography
    Column(Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (step != null) {
                Box(Modifier.size(28.dp).background(colors.tint, DadaTheme.shapes.pill), contentAlignment = Alignment.Center) {
                    val fontSize = with(LocalDensity.current) { 15.dp.toSp() }
                    Text(step.toString(), style = type.label, fontSize = fontSize, color = colors.primary)
                }
            }
            Text(title, style = type.title, color = colors.ink, modifier = Modifier.semantics { heading() })
        }
        if (body != null) Text(body, style = type.bodySmall, color = colors.muted, modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(14.dp))
        content()
    }
}

@Composable
private fun ErrorText(text: String) {
    Text(text, style = DadaTheme.typography.caption, color = DadaTheme.colors.sosDeep, modifier = Modifier.padding(top = 6.dp))
}

private fun PinPolicy.Verdict.messageRes(): Int = when (this) {
    PinPolicy.Verdict.TOO_SIMPLE -> R.string.onboarding_pin_error_simple
    else -> R.string.onboarding_pin_error_length
}

@PhonePreviews
@Composable
private fun SafeSetupPreview() = DadaTheme {
    SafeSetupScreen(
        SafeSetupUiState(nickname = "Meron", pin = "20", contactName = "Almaz", contactRelation = "Sister", contactPhone = "+251 91 100 0000"),
        {},
        {},
    )
}
