package org.recitelabs.dadalink.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.recitelabs.dadalink.core.designsystem.R
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme

/** A person, shown as their initial. Decorative: the name is always written next to it. */
@Composable
fun ContactAvatar(name: String, modifier: Modifier = Modifier, size: Dp = 48.dp) {
    val colors = DadaTheme.colors
    Box(
        modifier = modifier.size(size).background(colors.avatar, DadaTheme.shapes.pill).clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        // Sized from the circle, not the font scale, so large text never spills out of it.
        val fontSize = with(LocalDensity.current) { (size * 0.4f).toSp() }
        Text(name.trim().take(1).uppercase(), style = DadaTheme.typography.titleSmall, fontSize = fontSize, color = colors.onAvatar)
    }
}

/** Dada herself: the brand rings on deep indigo. */
@Composable
fun DadaAvatar(modifier: Modifier = Modifier, size: Dp = 50.dp) {
    Box(modifier.size(size).background(DadaTheme.colors.primaryDeep, DadaTheme.shapes.pill), contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.ic_dada_logo_on_dark), contentDescription = null, modifier = Modifier.size(size * 0.66f))
    }
}

/** Messenger-style row: round leading picture, name, one quiet line, and an optional trailing action. */
@Composable
fun DadaConversationRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 74.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        leading()
        Column(Modifier.weight(1f)) {
            Text(title, style = DadaTheme.typography.rowTitle, color = DadaTheme.colors.ink)
            Text(subtitle, style = DadaTheme.typography.bodySmall, color = DadaTheme.colors.muted)
        }
        trailing?.invoke()
    }
}

/** Round icon button with a 48dp touch target and a smaller visible circle. */
@Composable
fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = DadaTheme.colors.surface,
    contentColor: Color = DadaTheme.colors.ink,
    size: Dp = 44.dp,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .clip(DadaTheme.shapes.pill)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription }
            .size(maxOf(size, 48.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(size).background(containerColor, DadaTheme.shapes.pill), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(22.dp))
        }
    }
}

/** Icon in a circle with a short label under it. Four fit across a 360dp phone. */
@Composable
fun DadaShortcut(label: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(DadaTheme.shapes.card)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconBadge(icon, containerColor = DadaTheme.colors.surface, size = 56.dp)
        Text(
            label,
            style = DadaTheme.typography.caption,
            fontWeight = FontWeight.Medium,
            color = DadaTheme.colors.ink,
            textAlign = TextAlign.Center,
        )
    }
}
