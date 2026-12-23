package org.recitelabs.dadalink.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.recitelabs.dadalink.core.designsystem.icon.DadaIcons
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme

/** Row of dots showing how many PIN digits were entered (never the digits themselves). */
@Composable
fun PinDots(filled: Int, length: Int, modifier: Modifier = Modifier, isError: Boolean = false, description: String) {
    val colors = DadaTheme.colors
    Row(
        modifier = modifier.semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        repeat(length) { index ->
            val on = index < filled
            Box(
                Modifier
                    .size(16.dp)
                    .background(
                        color = when {
                            isError -> colors.sos
                            on -> colors.primary
                            else -> colors.ground
                        },
                        shape = CircleShape,
                    )
                    .border(2.dp, if (isError) colors.sos else colors.primary, CircleShape),
            )
        }
    }
}

/** 3x4 numeric keypad with round keys, like the phone's own lock screen. */
@Composable
fun NumberPad(
    onDigit: (Char) -> Unit,
    onDelete: () -> Unit,
    deleteContentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(modifier = modifier.alpha(if (enabled) 1f else 0.4f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        listOf("123", "456", "789").forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
                row.forEach { digit -> PadKey(enabled, onClick = { onDigit(digit) }) { KeyText(digit.toString()) } }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
            Spacer(Modifier.size(KeySize))
            PadKey(enabled, onClick = { onDigit('0') }) { KeyText("0") }
            PadKey(enabled, onClick = onDelete, contentDescription = deleteContentDescription, color = Color.Transparent) {
                Icon(DadaIcons.Backspace, contentDescription = null, tint = DadaTheme.colors.ink)
            }
        }
    }
}

private val KeySize = 74.dp
private val KeyGap = 22.dp

@Composable
private fun PadKey(
    enabled: Boolean,
    onClick: () -> Unit,
    contentDescription: String? = null,
    color: Color = DadaTheme.colors.surface,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(KeySize)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier),
        shape = CircleShape,
        color = color,
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

@Composable
private fun KeyText(text: String) {
    // Sized from the key, not the font scale, so large text never spills out of it.
    val fontSize = with(LocalDensity.current) { 28.dp.toSp() }
    Text(text = text, style = DadaTheme.typography.headline, fontSize = fontSize, fontWeight = FontWeight.SemiBold, color = DadaTheme.colors.ink)
}
