package org.recitelabs.dadalink.feature.assistant

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.os.ConfigurationCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.PI
import kotlin.math.sin
import org.recitelabs.dadalink.core.designsystem.component.CircleIconButton
import org.recitelabs.dadalink.core.designsystem.component.DadaAvatar
import org.recitelabs.dadalink.core.designsystem.component.DadaButton
import org.recitelabs.dadalink.core.designsystem.component.DadaButtonPair
import org.recitelabs.dadalink.core.designsystem.component.DadaButtonStyle
import org.recitelabs.dadalink.core.designsystem.component.DadaCard
import org.recitelabs.dadalink.core.designsystem.component.DadaTextButton
import org.recitelabs.dadalink.core.designsystem.component.IconBadge
import org.recitelabs.dadalink.core.designsystem.component.SosPill
import org.recitelabs.dadalink.core.designsystem.component.pressScale
import org.recitelabs.dadalink.core.designsystem.icon.DadaIcons
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme
import org.recitelabs.dadalink.core.model.AssistantError
import org.recitelabs.dadalink.core.model.ChatMessage
import org.recitelabs.dadalink.core.model.ChatRole
import org.recitelabs.dadalink.core.model.EmergencyContact
import org.recitelabs.dadalink.core.model.EmergencyNotice
import org.recitelabs.dadalink.core.model.SourceRef
import org.recitelabs.dadalink.core.ui.HideIconButton
import org.recitelabs.dadalink.core.ui.PhonePreviews
import org.recitelabs.dadalink.core.ui.R as CoreUiR
import org.recitelabs.dadalink.core.ui.SecureScreen
import org.recitelabs.dadalink.core.ui.dial
import org.recitelabs.dadalink.core.ui.simpleMarkdown

@Composable
internal fun AskDestination(onBack: () -> Unit, onSos: () -> Unit, onAddToLog: () -> Unit, viewModel: AskViewModel = hiltViewModel()) {
    BackHandler(onBack = onBack)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val speech = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val text = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (result.resultCode == Activity.RESULT_OK && !text.isNullOrBlank()) viewModel.onAction(AskAction.Ask(text))
    }
    val startVoice = {
        val locale = ConfigurationCompat.getLocales(configuration)[0]
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale?.toLanguageTag())
            .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        try { speech.launch(intent) } catch (_: ActivityNotFoundException) { /* no recogniser installed: typing still works */ }
    }
    LaunchedEffect(state.startVoice) {
        if (state.startVoice) {
            viewModel.onAction(AskAction.VoiceConsumed)
            startVoice()
        }
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    AskScreen(
        state = state,
        onAction = viewModel::onAction,
        onBack = onBack,
        onSos = onSos,
        onVoice = startVoice,
        onCall = { context.dial(it) },
        onAddToLog = onAddToLog,
    )
}

/**
 * 02 Ask Dada, as a chat: her questions are bubbles, Dada's answers are plain readable text.
 * FLAG_SECURE: the conversation can't be screenshotted or seen in Recents.
 */
@Composable
fun AskScreen(
    state: AskUiState,
    onAction: (AskAction) -> Unit,
    onBack: () -> Unit,
    onSos: () -> Unit,
    onVoice: () -> Unit,
    modifier: Modifier = Modifier,
    onCall: (String) -> Unit = {},
    onAddToLog: () -> Unit = {},
) {
    SecureScreen()
    val listState = rememberLazyListState()
    // A new question goes to the top with its answer growing below it. Not re-run while streaming,
    // so she can scroll freely.
    LaunchedEffect(state.messages.size) {
        val question = state.messages.indexOfLast { it.role == ChatRole.USER }
        if (question >= 0) listState.animateScrollToItem(question + if (state.showEmergencyBanner) 1 else 0)
    }
    Column(modifier.fillMaxSize().background(DadaTheme.colors.ground).statusBarsPadding().imePadding()) {
        ChatHeader(onBack, onSos)
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (state.messages.isEmpty()) {
                item { Text(stringResource(R.string.assistant_intro), style = DadaTheme.typography.body, color = DadaTheme.colors.ink) }
                item { Examples(enabled = !state.isAnswering) { onAction(AskAction.Ask(it)) } }
            }
            if (state.showEmergencyBanner) item { EmergencyBanner(onSos) }
            items(state.messages, key = { it.id }) { message ->
                if (message.role == ChatRole.USER) {
                    UserBubble(message.text)
                } else {
                    Answer(
                        message = message,
                        isLast = message == state.messages.last(),
                        aboutRights = message.id in state.rightsAnswers,
                        embassyNumber = state.embassyNumber,
                        onAction = onAction,
                        onSos = onSos,
                        onCall = onCall,
                        onAddToLog = onAddToLog,
                    )
                }
            }
            item {
                Text(stringResource(CoreUiR.string.core_ui_disclaimer), style = DadaTheme.typography.caption, color = DadaTheme.colors.muted)
            }
        }
        InputBar(state, onAction, onVoice)
    }
}

/** Questions to tap when she does not know how to start, or finds typing hard. */
@Composable
private fun Examples(enabled: Boolean, onAsk: (String) -> Unit) {
    val colors = DadaTheme.colors
    val questions = listOf(
        stringResource(R.string.assistant_example_passport) to DadaIcons.RightsOutline,
        stringResource(R.string.assistant_example_salary) to DadaIcons.WageOutline,
        stringResource(R.string.assistant_example_lonely) to DadaIcons.HealthOutline,
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(R.string.assistant_examples),
            style = DadaTheme.typography.label,
            color = colors.muted,
            modifier = Modifier.padding(bottom = 4.dp).semantics { heading() },
        )
        questions.forEach { (question, icon) ->
            val interaction = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pressScale(interaction)
                    .clip(DadaTheme.shapes.card)
                    .background(colors.surface)
                    .clickable(interactionSource = interaction, indication = LocalIndication.current, enabled = enabled, role = Role.Button) { onAsk(question) }
                    .heightIn(min = 64.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                IconBadge(icon)
                Text(question, style = DadaTheme.typography.body, fontWeight = FontWeight.Medium, color = colors.ink, modifier = Modifier.weight(1f))
                Icon(DadaIcons.Chevron, contentDescription = null, tint = colors.muted, modifier = Modifier.size(22.dp))
            }
        }
    }
}

/** Dada is working on it. The spoken label is on the answer; these are only for the eye. */
@Composable
private fun TypingDots() {
    val transition = rememberInfiniteTransition(label = "typing")
    val phase by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(1_200, easing = LinearEasing)), label = "phase")
    val color = DadaTheme.colors.primary
    Canvas(Modifier.size(width = 44.dp, height = 24.dp)) {
        repeat(3) { index ->
            val wave = sin((phase - index * 0.16f) * 2 * PI).toFloat().coerceAtLeast(0f)
            drawCircle(
                color = color.copy(alpha = 0.35f + 0.65f * wave),
                radius = 4.dp.toPx(),
                center = Offset(6.dp.toPx() + index * 14.dp.toPx(), size.height / 2 - 4.dp.toPx() * wave),
            )
        }
    }
}

@Composable
private fun ChatHeader(onBack: () -> Unit, onSos: () -> Unit) {
    val colors = DadaTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 4.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(DadaIcons.Back, contentDescription = stringResource(CoreUiR.string.core_ui_back), tint = colors.ink)
        }
        DadaAvatar(size = 42.dp)
        Column(Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(stringResource(R.string.assistant_name), style = DadaTheme.typography.rowTitle, color = colors.ink)
            Text(stringResource(R.string.assistant_not_saved), style = DadaTheme.typography.caption, color = colors.muted)
        }
        SosPill(label = stringResource(R.string.assistant_open_sos), onClick = onSos)
        Spacer(Modifier.width(8.dp))
        HideIconButton()
    }
    HorizontalDivider(color = colors.line)
}

@Composable
private fun UserBubble(text: String) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        Text(
            text,
            style = DadaTheme.typography.body,
            color = DadaTheme.colors.onPrimary,
            modifier = Modifier
                .widthIn(max = 300.dp)
                .background(DadaTheme.colors.primary, RoundedCornerShape(22.dp, 22.dp, 6.dp, 22.dp))
                .padding(horizontal = 18.dp, vertical = 13.dp),
        )
    }
}

@Composable
private fun Answer(
    message: ChatMessage,
    isLast: Boolean,
    aboutRights: Boolean,
    embassyNumber: String?,
    onAction: (AskAction) -> Unit,
    onSos: () -> Unit,
    onCall: (String) -> Unit,
    onAddToLog: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // The server puts SOS and local numbers first in a dangerous answer: so do we.
        message.emergency?.let { EmergencyNoticeCard(it, onSos, onCall) }
        val error = message.error
        if (error != null) {
            ErrorCard(error, onRetry = { onAction(AskAction.Retry) })
            return@Column
        }
        AnswerText(message)
        if (message.isStreaming) return@Column
        if (isLast && message.followUps.isNotEmpty()) FollowUps(message.followUps) { onAction(AskAction.Ask(it)) }
        if (aboutRights) {
            val log: @Composable (Modifier) -> Unit = {
                DadaButton(stringResource(R.string.assistant_add_to_log), onAddToLog, it, DadaButtonStyle.Secondary)
            }
            if (embassyNumber == null) {
                DadaButtonPair(first = log)
            } else {
                DadaButtonPair(
                    first = { DadaButton(stringResource(R.string.assistant_call_embassy), { onCall(embassyNumber) }, it, DadaButtonStyle.Secondary) },
                    second = log,
                )
            }
        }
        if (message.sources.any { it.contentId != null }) {
            FeedbackRow(message.feedback) { helpful -> onAction(AskAction.Feedback(message.id, helpful)) }
        }
    }
}

@Composable
private fun AnswerText(message: ChatMessage) {
    val colors = DadaTheme.colors
    val type = DadaTheme.typography
    val typing = stringResource(R.string.assistant_typing)
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().semantics {
            liveRegion = LiveRegionMode.Polite
            if (message.isStreaming && message.text.isEmpty()) contentDescription = typing
        },
    ) {
        if (message.text.isEmpty()) {
            if (message.isStreaming) TypingDots()
            return@Column
        }
        val blocks = remember(message.text) { parseAnswer(message.text) }
        blocks.forEach { block ->
            when (block) {
                is AnswerBlock.Lead -> Text(simpleMarkdown(block.text), style = type.title, color = colors.ink)
                is AnswerBlock.Paragraph -> Text(simpleMarkdown(block.text), style = type.body, color = colors.ink)
                is AnswerBlock.Steps -> StepsCard(block)
                is AnswerBlock.Sources -> Text(block.text, style = type.caption, color = colors.muted)
            }
        }
        // Listed once: either Dada's own numbered list above, or the citations sent with the answer.
        if (blocks.none { it is AnswerBlock.Sources }) {
            message.sources.forEach { source ->
                val reviewed = source.reviewedBy?.let { "\n" + stringResource(R.string.assistant_reviewed_by, it) }.orEmpty()
                Text(stringResource(R.string.assistant_source, source.title) + reviewed, style = type.caption, color = colors.muted)
            }
        }
    }
}

@Composable
private fun StepsCard(steps: AnswerBlock.Steps) {
    val colors = DadaTheme.colors
    val type = DadaTheme.typography
    DadaCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), contentPadding = 18.dp) {
        steps.title?.let { Text(simpleMarkdown(it), style = type.label, color = colors.muted, modifier = Modifier.padding(bottom = 4.dp)) }
        steps.items.forEachIndexed { index, item ->
            if (index > 0) HorizontalDivider(color = colors.line)
            Row(Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (steps.numbered) "${index + 1}" else "•", style = type.body, fontWeight = FontWeight.Bold, color = colors.primary)
                Text(simpleMarkdown(item), style = type.body, color = colors.ink)
            }
        }
    }
}

@Composable
private fun FollowUps(questions: List<String>, onAsk: (String) -> Unit) {
    val colors = DadaTheme.colors
    DadaCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), contentPadding = 0.dp) {
        Text(
            stringResource(R.string.assistant_next),
            style = DadaTheme.typography.label,
            color = colors.muted,
            modifier = Modifier.padding(start = 18.dp, top = 16.dp, bottom = 4.dp),
        )
        questions.forEachIndexed { index, question ->
            if (index > 0) HorizontalDivider(color = colors.line, modifier = Modifier.padding(horizontal = 18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { onAsk(question) }
                    .heightIn(min = 52.dp)
                    .padding(start = 18.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(question, style = DadaTheme.typography.body, fontWeight = FontWeight.Medium, color = colors.ink, modifier = Modifier.weight(1f))
                Icon(DadaIcons.Chevron, contentDescription = null, tint = colors.muted, modifier = Modifier.size(22.dp))
            }
        }
    }
}

/** Calm, specific failure messages; SOS and Help numbers never depend on this working. */
@Composable
private fun ErrorCard(error: AssistantError, onRetry: () -> Unit) {
    val text = when (error) {
        AssistantError.OFFLINE -> R.string.assistant_offline
        AssistantError.QUOTA -> R.string.assistant_quota
        AssistantError.UNAVAILABLE -> R.string.assistant_error
    }
    DadaCard(containerColor = DadaTheme.colors.accentTint, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(text), style = DadaTheme.typography.bodySmall, color = DadaTheme.colors.ink)
        if (error != AssistantError.QUOTA) DadaTextButton(stringResource(R.string.assistant_retry), onClick = onRetry)
    }
}

@Composable
private fun EmergencyNoticeCard(notice: EmergencyNotice, onSos: () -> Unit, onCall: (String) -> Unit) {
    val colors = DadaTheme.colors
    DadaCard(modifier = Modifier.fillMaxWidth(), containerColor = colors.sosTint, border = BorderStroke(1.dp, colors.sos.copy(alpha = 0.3f))) {
        Text(stringResource(R.string.assistant_emergency_title), style = DadaTheme.typography.titleSmall, color = colors.sos)
        Text(notice.message, style = DadaTheme.typography.bodySmall, color = colors.ink)
        Spacer(Modifier.size(8.dp))
        DadaButton(stringResource(R.string.assistant_open_sos), onClick = onSos, style = DadaButtonStyle.Danger)
        notice.contacts.forEach { contact ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(contact.phone, style = DadaTheme.typography.titleSmall, color = colors.sos)
                    Text(contact.name, style = DadaTheme.typography.caption, color = colors.ink)
                }
                IconButton(onClick = { onCall(contact.phone) }) {
                    Icon(DadaIcons.Call, contentDescription = stringResource(R.string.assistant_call_number, contact.phone), tint = colors.sos)
                }
            }
        }
    }
}

@Composable
private fun FeedbackRow(given: Boolean?, onFeedback: (Boolean) -> Unit) {
    val colors = DadaTheme.colors
    if (given != null) {
        Text(stringResource(R.string.assistant_feedback_thanks), style = DadaTheme.typography.caption, color = colors.muted)
        return
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.assistant_feedback_question), style = DadaTheme.typography.caption, color = colors.muted)
        DadaTextButton(stringResource(R.string.assistant_feedback_yes), onClick = { onFeedback(true) })
        DadaTextButton(stringResource(R.string.assistant_feedback_no), onClick = { onFeedback(false) })
    }
}

@Composable
private fun EmergencyBanner(onSos: () -> Unit) {
    val colors = DadaTheme.colors
    DadaCard(modifier = Modifier.fillMaxWidth(), containerColor = colors.sosTint, border = BorderStroke(1.dp, colors.sos.copy(alpha = 0.3f))) {
        Text(stringResource(R.string.assistant_emergency_title), style = DadaTheme.typography.titleSmall, color = colors.sos)
        Text(stringResource(R.string.assistant_emergency_body), style = DadaTheme.typography.bodySmall, color = colors.ink)
        Spacer(Modifier.size(8.dp))
        DadaButton(stringResource(R.string.assistant_open_sos), onClick = onSos, style = DadaButtonStyle.Danger)
    }
}

@Composable
private fun InputBar(state: AskUiState, onAction: (AskAction) -> Unit, onVoice: () -> Unit) {
    val colors = DadaTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 54.dp)
                .background(colors.surface, RoundedCornerShape(27.dp))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (state.input.isEmpty()) Text(stringResource(R.string.assistant_input), style = DadaTheme.typography.body, color = colors.muted)
            BasicTextField(
                value = state.input,
                onValueChange = { onAction(AskAction.InputChanged(it)) },
                textStyle = DadaTheme.typography.body.copy(color = colors.ink),
                cursorBrush = SolidColor(colors.primary),
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onAction(AskAction.Send) }),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        val typing = state.input.isNotBlank()
        val enabled = !typing || state.canSend
        CircleIconButton(
            icon = if (typing) DadaIcons.Send else DadaIcons.Mic,
            contentDescription = stringResource(if (typing) R.string.assistant_send else R.string.assistant_voice),
            onClick = { if (typing) onAction(AskAction.Send) else onVoice() },
            containerColor = if (enabled) colors.primary else colors.line,
            contentColor = if (enabled) colors.onPrimary else colors.muted,
            size = 54.dp,
            enabled = enabled,
        )
    }
}

@PhonePreviews
@Composable
private fun AskPreview() = DadaTheme {
    AskScreen(
        state = AskUiState(
            messages = listOf(
                ChatMessage("1", ChatRole.USER, "Can my madam keep my passport?"),
                ChatMessage(
                    "2", ChatRole.ASSISTANT,
                    "No. In Saudi Arabia your employer is not allowed to keep your passport or iqama without your agreement.",
                    sources = listOf(SourceRef("Your rights in Saudi Arabia", "DadaLink content team", "rights-sa")),
                    emergency = EmergencyNotice(
                        "If you are in danger right now, press SOS, and call: Police 999.",
                        listOf(EmergencyContact("Police", "999")),
                    ),
                    followUps = listOf("How do I report it?", "Call the embassy"),
                ),
            ),
        ),
        onAction = {}, onBack = {}, onSos = {}, onVoice = {},
    )
}
