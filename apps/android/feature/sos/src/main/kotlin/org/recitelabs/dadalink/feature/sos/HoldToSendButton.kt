package org.recitelabs.dadalink.feature.sos

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import kotlinx.coroutines.launch
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme
import org.recitelabs.dadalink.core.designsystem.theme.InterFontFamily

enum class HoldState { Idle, Holding, Released }

/**
 * Press-and-hold SOS: a ring fills over [holdMillis] while the seconds count down; releasing early
 * cancels. Prevents pocket triggers. Screen-reader users activate it with a double tap (an
 * explicit, deliberate gesture). [onHoldState] lets the screen say what is happening.
 */
@Composable
fun HoldToSendButton(
    label: String,
    accessibilityLabel: String,
    enabled: Boolean,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 300.dp,
    holdMillis: Int = 3_000,
    onHoldState: (HoldState) -> Unit = {},
) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val colors = DadaTheme.colors
    val currentOnComplete by rememberUpdatedState(onComplete)
    val currentOnHoldState by rememberUpdatedState(onHoldState)
    var holding by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .size(size)
            .semantics {
                role = Role.Button
                contentDescription = accessibilityLabel
                onClick { if (enabled) onComplete(); enabled }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures(onPress = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    holding = true
                    currentOnHoldState(HoldState.Holding)
                    val job = scope.launch(RealTime) {
                        progress.animateTo(1f, tween(durationMillis = (holdMillis * (1f - progress.value)).toInt(), easing = LinearEasing))
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        holding = false
                        currentOnHoldState(HoldState.Idle)
                        currentOnComplete()
                    }
                    tryAwaitRelease()
                    if (progress.value < 1f) {
                        job.cancel()
                        holding = false
                        currentOnHoldState(HoldState.Released)
                        scope.launch { progress.animateTo(0f, tween(200)) }
                    } else {
                        scope.launch { progress.snapTo(0f) }
                    }
                })
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = this.size.width * RING_FRACTION
            val inset = stroke / 2
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(colors.sosTint, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
            drawArc(colors.sosDeep, -90f, 360f * progress.value, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Box(
            Modifier
                .padding(size * RING_FRACTION)
                .fillMaxSize()
                .background(if (enabled) colors.sos else colors.line, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            // Sized from the circle, not the font scale, so it always fits.
            val fontSize = with(LocalDensity.current) { (size * 0.22f).toSp() }
            // Changes once a second, not on every frame of the ring.
            val secondsLeft by remember(holdMillis) { derivedStateOf { ceil(holdMillis * (1f - progress.value) / 1_000f).toInt().coerceAtLeast(1) } }
            Text(if (holding) "$secondsLeft" else label, color = colors.onSos, fontFamily = InterFontFamily, fontSize = fontSize, fontWeight = FontWeight.ExtraBold)
        }
    }
}

/** Width of the progress ring relative to the button. */
private const val RING_FRACTION = 0.08f

/**
 * The hold is a safety delay, not decoration. Without this, phones with animations turned off (some
 * do it in battery saver) would skip the wait and send on the first touch.
 */
private object RealTime : MotionDurationScale {
    override val scaleFactor = 1f
}
