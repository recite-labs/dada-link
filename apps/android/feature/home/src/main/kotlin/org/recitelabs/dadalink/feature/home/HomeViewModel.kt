package org.recitelabs.dadalink.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.recitelabs.dadalink.core.domain.repository.ContentRepository
import org.recitelabs.dadalink.core.domain.repository.SettingsRepository
import org.recitelabs.dadalink.core.domain.usecase.CheckInUseCase
import org.recitelabs.dadalink.core.model.HelpDirectory
import org.recitelabs.dadalink.core.model.TrustedContact
import java.time.Instant
import javax.inject.Inject

data class HomeUiState(
    val nickname: String? = null,
    val contact: TrustedContact? = null,
    val lastCheckIn: Instant? = null,
    /** Numbers for the user's country; null until loaded or when the country has none. */
    val directory: HelpDirectory? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val content: ContentRepository,
    private val checkIn: CheckInUseCase,
) : ViewModel() {

    /** Stored on the phone; re-emits when a background sync brings newer numbers. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val directory: Flow<HelpDirectory?> = settings.settings
        .map { it.country to it.language }
        .distinctUntilChanged()
        .flatMapLatest { (country, language) -> content.observeHelpDirectory(country, language) }

    val uiState: StateFlow<HomeUiState> = combine(settings.settings, directory) { s, numbers ->
        HomeUiState(s.nickname, s.trustedContact, s.lastCheckIn, numbers)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    /** Called after the check-in message was handed to the SMS / share app. */
    fun onCheckedIn() {
        viewModelScope.launch { checkIn() }
    }
}
