package org.recitelabs.dadalink.feature.home

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.recitelabs.dadalink.core.domain.usecase.CheckInUseCase
import org.recitelabs.dadalink.core.model.Country
import org.recitelabs.dadalink.core.model.UserSettings
import org.recitelabs.dadalink.core.testing.MainDispatcherRule
import org.recitelabs.dadalink.core.testing.TestData
import org.recitelabs.dadalink.core.testing.fake.FakeContentRepository
import org.recitelabs.dadalink.core.testing.fake.FakeSettingsRepository
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class HomeViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val settings = FakeSettingsRepository(UserSettings(isOnboarded = true, nickname = "Meron", trustedContact = TestData.almaz))
    private val content = FakeContentRepository()
    private val clock = Clock.fixed(Instant.parse("2026-10-31T09:00:00Z"), ZoneOffset.UTC)
    private val viewModel = HomeViewModel(settings, content, CheckInUseCase(settings, clock))

    @Test fun `exposes the greeting and the numbers for her country`() = runTest {
        val state = viewModel.uiState.first { it.nickname != null }
        assertEquals("Meron", state.nickname)
        assertEquals("911", state.directory?.emergency?.phone)
    }

    @Test fun `numbers follow a finished sync and a change of country`() = runTest {
        viewModel.uiState.first { it.directory != null }

        val newer = TestData.saudiDirectory.copy(emergency = TestData.saudiDirectory.emergency.copy(phone = "112"))
        content.directories = mapOf(Country.SAUDI_ARABIA to newer)
        viewModel.uiState.first { it.directory?.emergency?.phone == "112" }

        settings.setCountry(Country.KUWAIT)
        viewModel.uiState.first { it.nickname != null && it.directory == null }
    }

    @Test fun `check-in records the time`() = runTest {
        viewModel.onCheckedIn()
        // Saved in the view model's own coroutine: wait for it instead of racing it.
        assertEquals(clock.instant(), settings.settings.mapNotNull { it.lastCheckIn }.first())
    }
}
