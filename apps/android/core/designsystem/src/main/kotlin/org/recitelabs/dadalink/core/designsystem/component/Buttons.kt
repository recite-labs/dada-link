package org.recitelabs.dadalink.core.designsystem.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme

private val ButtonHeight = 56.dp
private val ButtonPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)

enum class DadaButtonStyle { Primary, Secondary, Danger, DangerSoft, Plain, Safe, Dark }

/** Pill-shaped, 56dp tall. Plain is white, for use on tinted cards. */
@Composable
fun DadaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: DadaButtonStyle = DadaButtonStyle.Primary,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val colors = DadaTheme.colors
    val (container, content) = when (style) {
        DadaButtonStyle.Primary -> colors.primary to colors.onPrimary
        DadaButtonStyle.Secondary -> colors.tint to colors.primary
        DadaButtonStyle.Danger -> colors.sos to colors.onSos
        DadaButtonStyle.DangerSoft -> colors.sosTint to colors.sosDeep
        DadaButtonStyle.Plain -> colors.ground to colors.ink
        DadaButtonStyle.Safe -> colors.safe to colors.onPrimary
        DadaButtonStyle.Dark -> colors.ink to colors.ground
    }
    val interaction = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        interactionSource = interaction,
        modifier = modifier.pressScale(interaction).defaultMinSize(minHeight = ButtonHeight),
        enabled = enabled,
        shape = DadaTheme.shapes.pill,
        contentPadding = ButtonPadding,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = colors.line,
            disabledContentColor = colors.muted,
        ),
    ) {
        ButtonContent(text, leadingIcon)
    }
}

@Composable
fun DadaTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = DadaTheme.colors.primary,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = color),
    ) {
        Text(text = text, style = DadaTheme.typography.label)
    }
}

/**
 * One or two buttons sharing a row, or stacked when large text would break their words.
 * Each button receives the modifier that gives it its width.
 */
@Composable
fun DadaButtonPair(modifier: Modifier = Modifier, first: @Composable (Modifier) -> Unit, second: @Composable ((Modifier) -> Unit)? = null) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (second != null && maxWidth / LocalDensity.current.fontScale >= 270.dp) {
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                first(Modifier.weight(1f).fillMaxHeight())
                second(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                first(Modifier.fillMaxWidth())
                second?.invoke(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun ButtonContent(text: String, leadingIcon: ImageVector?) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        if (leadingIcon != null) {
            Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = DadaTheme.typography.label, textAlign = TextAlign.Center)
    }
}
