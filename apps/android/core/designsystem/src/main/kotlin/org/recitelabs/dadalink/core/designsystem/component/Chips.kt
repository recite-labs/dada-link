package org.recitelabs.dadalink.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme
import org.recitelabs.dadalink.core.designsystem.theme.MinTouchTarget

enum class ChipTone { Neutral, Danger }

/** Selectable chip (country, kind of entry, date). The Danger tone uses the SOS tint. */
@Composable
fun DadaChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    tone: ChipTone = ChipTone.Neutral,
) {
    val colors = DadaTheme.colors
    val container = when {
        tone == ChipTone.Danger -> colors.sosTint
        selected -> colors.primary
        else -> colors.surface
    }
    val content = when {
        tone == ChipTone.Danger -> colors.sosDeep
        selected -> colors.onPrimary
        else -> colors.ink
    }
    Surface(
        modifier = modifier
            .selectable(selected = selected, role = Role.Button, onClick = onClick),
        shape = DadaTheme.shapes.pill,
        color = container,
        contentColor = content,
    ) {
        Box(Modifier.defaultMinSize(minHeight = MinTouchTarget), contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = DadaTheme.typography.label,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }
    }
}
