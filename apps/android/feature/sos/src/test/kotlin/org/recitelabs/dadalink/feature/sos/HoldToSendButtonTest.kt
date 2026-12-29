package org.recitelabs.dadalink.feature.sos

import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme
import org.robolectric.RobolectricTestRunner

/** The phone here has animations turned off, as some phones do in battery saver. The wait must still be real. */
@RunWith(RobolectricTestRunner::class)
class HoldToSendButtonTest {
    @get:Rule val compose = createComposeRule(
        effectContext = object : MotionDurationScale {
            override val scaleFactor = 0f
        },
    )

    private var sent = 0
    private val states = mutableListOf<HoldState>()
    private val button get() = compose.onNodeWithContentDescription("hold")

    @Before fun show() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            DadaTheme {
                HoldToSendButton("SOS", "hold", enabled = true, onComplete = { sent++ }, onHoldState = { states += it })
            }
        }
        compose.mainClock.advanceTimeByFrame()
    }

    @Test fun `letting go early sends nothing`() {
        button.performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(2_500)
        button.performTouchInput { up() }
        compose.mainClock.advanceTimeBy(5_000)

        assertEquals(0, sent)
        assertEquals(listOf(HoldState.Holding, HoldState.Released), states)
    }

    @Test fun `holding for three seconds sends once`() {
        button.performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(1_500)
        compose.onNodeWithText("2", useUnmergedTree = true).assertExists()
        assertEquals(0, sent)
        compose.mainClock.advanceTimeBy(2_000)
        button.performTouchInput { up() }
        compose.mainClock.advanceTimeBy(1_000)

        assertEquals(1, sent)
        assertEquals(listOf(HoldState.Holding, HoldState.Idle), states)
    }
}
