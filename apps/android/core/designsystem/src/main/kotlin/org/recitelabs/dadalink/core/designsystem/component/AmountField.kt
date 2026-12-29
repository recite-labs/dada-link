package org.recitelabs.dadalink.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme

/**
 * A whole amount of money, large enough to check at a glance. Digits are grouped while she types
 * and get smaller when the number is long. [value] stays plain digits.
 */
@Composable
fun DadaAmountField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    currency: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorText: String? = null,
    imeAction: ImeAction = ImeAction.Next,
) {
    val colors = DadaTheme.colors
    val type = DadaTheme.typography
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val accent by animateColorAsState(
        when {
            isError -> colors.sosDeep
            focused -> colors.primary
            else -> colors.muted
        },
        label = "amount",
    )
    val size = when {
        value.length <= 5 -> 40.sp
        value.length <= 7 -> 32.sp
        else -> 26.sp
    }
    val number = type.display.copy(fontSize = size, lineHeight = 46.sp)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = number.copy(color = if (focused) colors.primary else colors.ink),
        cursorBrush = SolidColor(colors.primary),
        interactionSource = interaction,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
        visualTransformation = ThousandsTransformation,
        modifier = modifier.fillMaxWidth().semantics {
            contentDescription = "$label, $currency"
            if (isError && errorText != null) error(errorText)
        },
        decorationBox = { input ->
            Column(Modifier.padding(vertical = 14.dp)) {
                Text(label, style = type.label, color = accent)
                Row {
                    Box(Modifier.weight(1f).alignByBaseline()) {
                        if (value.isEmpty()) Text("0", style = number, color = if (isError) colors.sosDeep else colors.muted.copy(alpha = 0.6f))
                        input()
                    }
                    Text(currency, style = type.title, color = colors.muted, modifier = Modifier.padding(start = 12.dp).alignByBaseline())
                }
            }
        },
    )
}

/** 1000000 is shown as 1,000,000 without changing what is stored. */
internal object ThousandsTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val out = groupThousands(digits)
        return TransformedText(
            AnnotatedString(out),
            object : OffsetMapping {
                /** The cursor sits after its digit, so a separator to its right is not counted. */
                override fun originalToTransformed(offset: Int): Int {
                    if (offset <= 0) return 0
                    var seen = 0
                    out.forEachIndexed { index, c -> if (c != SEPARATOR && ++seen == offset) return index + 1 }
                    return out.length
                }

                override fun transformedToOriginal(offset: Int): Int = out.take(offset).count { it != SEPARATOR }
            },
        )
    }
}

private const val SEPARATOR = ','

internal fun groupThousands(digits: String): String = digits.reversed().chunked(3).joinToString(SEPARATOR.toString()).reversed()
