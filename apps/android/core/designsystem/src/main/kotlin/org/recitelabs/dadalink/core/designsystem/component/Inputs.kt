package org.recitelabs.dadalink.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.recitelabs.dadalink.core.designsystem.icon.DadaIcons
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme

@Composable
fun DadaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    isError: Boolean = false,
    supportingText: String? = null,
) {
    val colors = DadaTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val outline = when {
        isError -> colors.sos
        focused -> colors.primary
        else -> Color.Transparent
    }
    Column(modifier.fillMaxWidth()) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().border(2.dp, outline, DadaTheme.shapes.card),
            label = { Text(label) },
            placeholder = placeholder?.let { { Text(it, color = colors.muted) } },
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            isError = isError,
            interactionSource = interaction,
            textStyle = DadaTheme.typography.body.copy(fontWeight = FontWeight.Medium),
            shape = DadaTheme.shapes.card,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                errorContainerColor = colors.surface,
                focusedTextColor = colors.ink,
                unfocusedTextColor = colors.ink,
                errorTextColor = colors.ink,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent,
                focusedLabelColor = colors.primary,
                unfocusedLabelColor = colors.muted,
                errorLabelColor = colors.sosDeep,
                cursorColor = colors.primary,
                errorCursorColor = colors.sos,
            ),
        )
        if (supportingText != null) {
            Text(
                supportingText,
                style = DadaTheme.typography.caption,
                color = if (isError) colors.sosDeep else colors.muted,
                modifier = Modifier.padding(start = 16.dp, top = 6.dp).semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

/** Settings-style row with a trailing switch; the whole row is the toggle target. */
@Composable
fun DadaSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = DadaTheme.typography.rowTitle, color = DadaTheme.colors.ink)
            if (subtitle != null) Text(subtitle, style = DadaTheme.typography.bodySmall, color = DadaTheme.colors.muted)
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedTrackColor = DadaTheme.colors.primary,
                uncheckedTrackColor = DadaTheme.colors.muted,
                uncheckedBorderColor = DadaTheme.colors.muted,
                uncheckedThumbColor = DadaTheme.colors.ground,
            ),
        )
    }
}

/** One of a few options (language, disguise): a quiet row, tinted with a tick when chosen. */
@Composable
fun DadaChoiceRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    trailingLabel: String? = null,
    titleFontFamily: FontFamily? = null,
) {
    val colors = DadaTheme.colors
    val type = DadaTheme.typography
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(DadaTheme.shapes.card)
            .background(if (selected) colors.tint else Color.Transparent)
            .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = type.rowTitle, fontFamily = titleFontFamily ?: type.rowTitle.fontFamily, color = if (enabled) colors.ink else colors.muted)
            if (subtitle != null) Text(subtitle, style = type.bodySmall, color = colors.muted)
        }
        when {
            trailingLabel != null -> Text(trailingLabel, style = type.bodySmall, color = colors.muted)
            selected -> Icon(DadaIcons.CheckCircle, contentDescription = null, tint = colors.primary, modifier = Modifier.size(26.dp))
            else -> Box(Modifier.padding(2.dp).size(22.dp).border(1.5.dp, colors.muted.copy(alpha = 0.7f), DadaTheme.shapes.pill))
        }
    }
}
