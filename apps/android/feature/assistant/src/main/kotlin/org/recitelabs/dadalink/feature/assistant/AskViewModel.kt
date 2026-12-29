package org.recitelabs.dadalink.feature.assistant

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.recitelabs.dadalink.core.domain.repository.ContentRepository
import org.recitelabs.dadalink.core.domain.repository.SettingsRepository
import org.recitelabs.dadalink.core.domain.usecase.AskDadaUseCase
import org.recitelabs.dadalink.core.domain.usecase.SendAssistantFeedbackUseCase
import org.recitelabs.dadalink.core.model.ArticleCategory
import org.recitelabs.dadalink.core.model.AssistantError
import org.recitelabs.dadalink.core.model.AssistantEvent
import org.recitelabs.dadalink.core.model.AssistantException
import org.recitelabs.dadalink.core.model.ChatMessage
import org.recitelabs.dadalink.core.model.ChatRole
import org.recitelabs.dadalink.core.model.SourceRef
import org.recitelabs.dadalink.feature.assistant.navigation.AskRoute
import java.io.IOException
import java.util.UUID
import javax.inject.Inject

data class AskUiState(
    val messages: List<ChatMessage> = emptyList(),
    val input: String = "",
    val isAnswering: Boolean = false,
    val showEmergency: Boolean = false,
    val startVoice: Boolean = false,
    /** Answers based on a rights article: "call embassy" and "add to log" make sense there, not under a health answer. */
    val rightsAnswers: Set<String> = emptySet(),
    val embassyNumber: String? = null,
) {
    val canSend: Boolean get() = input.isNotBlank() && !isAnswering

    /** The generic banner is only needed until an answer carries the server's own emergency notice. */
    val showEmergencyBanner: Boolean get() = showEmergency && messages.none { it.emergency != null }
}

sealed interface AskAction {
    data class InputChanged(val text: String) : AskAction
    data object Send : AskAction
    data class Ask(val text: String) : AskAction
    data object Retry : AskAction
    data object VoiceConsumed : AskAction
    data class Feedback(val messageId: String, val helpful: Boolean) : AskAction
}

/** Conversation lives only in this ViewModel: nothing is written to disk. */
@HiltViewModel
class AskViewModel @Inject constructor(
    private val askDada: AskDadaUseCase,
    private val sendFeedback: SendAssistantFeedbackUseCase,
    private val settings: SettingsRepository,
    private val content: ContentRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val route = runCatching { savedStateHandle.toRoute<AskRoute>() }.getOrDefault(AskRoute())
    private val state = MutableStateFlow(AskUiState(startVoice = route.voice))
    val uiState: StateFlow<AskUiState> = state.asStateFlow()
    private var answering: Job? = null

    init {
        route.question?.takeIf { it.isNotBlank() }?.let(::ask)
    }

    fun onAction(action: AskAction) {
        when (action) {
            is AskAction.InputChanged -> state.update { it.copy(input = action.text.take(MAX_INPUT)) }
            AskAction.Send -> state.value.input.takeIf { state.value.canSend }?.let { text ->
                state.update { it.copy(input = "") }
                ask(text)
            }
            is AskAction.Ask -> if (!state.value.isAnswering) ask(action.text)
            AskAction.Retry -> retry()
            AskAction.VoiceConsumed -> state.update { it.copy(startVoice = false) }
            is AskAction.Feedback -> feedback(action.messageId, action.helpful)
        }
    }

    private fun ask(text: String) {
        val user = ChatMessage(newId(), ChatRole.USER, text.trim())
        state.update { it.copy(messages = it.messages + user) }
        stream()
    }

    private fun feedback(id: String, helpful: Boolean) {
        val answer = state.value.messages.firstOrNull { it.id == id && it.feedback == null } ?: return
        updateAnswer(id) { it.copy(feedback = helpful) }
        viewModelScope.launch { sendFeedback(answer, helpful) }
    }

    private fun retry() {
        if (state.value.isAnswering) return
        state.update { s -> s.copy(messages = s.messages.filterNot { it.isError }) }
        stream()
    }

    private fun stream() {
        val conversation = state.value.messages
        val answerId = newId()
        state.update {
            it.copy(isAnswering = true, messages = it.messages + ChatMessage(answerId, ChatRole.ASSISTANT, "", isStreaming = true))
        }
        answering?.cancel()
        answering = viewModelScope.launch {
            try {
                askDada(conversation).collect { event ->
                    apply(answerId, event)
                    if (event is AssistantEvent.Sources) offerActions(answerId, event.sources)
                }
                updateAnswer(answerId) { it.copy(isStreaming = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: AssistantException) {
                fail(answerId, e.error)
            } catch (_: IOException) {
                fail(answerId, AssistantError.OFFLINE)
            } catch (_: Exception) {
                fail(answerId, AssistantError.UNAVAILABLE)
            } finally {
                state.update { it.copy(isAnswering = false) }
            }
        }
    }

    /** Reads the phone's own copy of the cited articles. A nicety: it must never break the answer. */
    private fun offerActions(id: String, sources: List<SourceRef>) = viewModelScope.launch {
        try {
            val user = settings.settings.first()
            val aboutRights = sources.mapNotNull { it.contentId }
                .any { content.article(it, user.language)?.category == ArticleCategory.RIGHTS }
            if (!aboutRights) return@launch
            val embassy = content.helpDirectory(user.country, user.language)?.embassy?.phone
            state.update { it.copy(rightsAnswers = it.rightsAnswers + id, embassyNumber = embassy) }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // No shortcuts then; Help and the log are still one tap away.
        }
    }

    /** Keeps an emergency notice that already arrived: it matters more than the failed text. */
    private fun fail(id: String, error: AssistantError) = updateAnswer(id) {
        it.copy(isStreaming = false, error = error, text = "", sources = emptyList(), followUps = emptyList())
    }

    private fun apply(id: String, event: AssistantEvent) = when (event) {
        is AssistantEvent.TextDelta -> updateAnswer(id) { it.copy(text = it.text + event.text) }
        is AssistantEvent.Sources -> updateAnswer(id) { it.copy(sources = event.sources) }
        is AssistantEvent.FollowUps -> updateAnswer(id) { it.copy(followUps = event.suggestions) }
        AssistantEvent.EmergencyDetected -> state.update { it.copy(showEmergency = true) }
        is AssistantEvent.Emergency -> state.update { s ->
            s.copy(showEmergency = true, messages = s.messages.map { if (it.id == id) it.copy(emergency = event.notice) else it })
        }
    }

    private fun updateAnswer(id: String, transform: (ChatMessage) -> ChatMessage) = state.update { s ->
        s.copy(messages = s.messages.map { if (it.id == id) transform(it) else it })
    }

    private fun newId() = UUID.randomUUID().toString()

    private companion object {
        const val MAX_INPUT = 1_000
    }
}
