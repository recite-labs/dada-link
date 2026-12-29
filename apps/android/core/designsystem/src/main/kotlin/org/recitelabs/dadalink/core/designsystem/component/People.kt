package org.recitelabs.dadalink.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.recitelabs.dadalink.core.designsystem.R
import org.recitelabs.dadalink.core.designsystem.component.IconBadge
import org.recitelabs.dadalink.core.designsystem.icon.DadaIcons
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

/** Messenger-style row: round leading picture, name, one quiet line, and an optional trailing action. [below] adds to the text column. */
@Composable
fun DadaConversationRow(
    title: String,
    subtitle: String?,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit,
    onClickLabel: String? = null,
    below: @Composable () -> Unit = {},
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClickLabel = onClickLabel, onClick = onClick) else Modifier)
            .heightIn(min = 74.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        leading()
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = DadaTheme.typography.rowTitle, color = DadaTheme.colors.ink)
            if (subtitle != null) Text(subtitle, style = DadaTheme.typography.bodySmall, color = DadaTheme.colors.muted)
            below()
        }
        trailing?.invoke()
    }
}

/** The usual row: a grey icon circle, or a red one when it is [urgent]. */
@Composable
fun DadaIconRow(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    urgent: Boolean = false,
    onClickLabel: String? = null,
    below: @Composable () -> Unit = {},
    trailing: @Composable (() -> Unit)? = null,
) = DadaConversationRow(
    title = title,
    subtitle = subtitle,
    onClick = onClick,
    modifier = modifier,
    leading = { RowIcon(icon, urgent) },
    onClickLabel = onClickLabel,
    below = below,
    trailing = trailing,
)

/** The 50dp circle in front of a row. */
@Composable
fun RowIcon(icon: ImageVector, urgent: Boolean = false) = IconBadge(
    icon = icon,
    containerColor = if (urgent) DadaTheme.colors.sosTint else DadaTheme.colors.line,
    contentColor = if (urgent) DadaTheme.colors.sosDeep else DadaTheme.colors.ink,
    size = 50.dp,
)

/** Green call circle, the same on every number in the app. */
@Composable
fun CallButton(contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) = CircleIconButton(
    icon = DadaIcons.Call,
    contentDescription = contentDescription,
    onClick = onClick,
    modifier = modifier,
    containerColor = DadaTheme.colors.safeTint,
    contentColor = DadaTheme.colors.safeDeep,
)

/** Something to read: title, up to two lines of summary, an optional [note] under it, and a chevron. */
@Composable
fun DadaArticleRow(title: String, summary: String, onClick: () -> Unit, modifier: Modifier = Modifier, note: String? = null) {
    val colors = DadaTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = DadaTheme.typography.rowTitle, color = colors.ink)
            Text(summary, style = DadaTheme.typography.bodySmall, color = colors.muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (note != null) Text(note, style = DadaTheme.typography.caption, color = colors.onAvatar)
        }
        Icon(DadaIcons.Chevron, contentDescription = null, tint = colors.muted, modifier = Modifier.size(24.dp))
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
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(if (size > 48.dp) size * 0.45f else 22.dp))
        }
    }
}

/** Icon in a circle with a short label under it. Four fit across a 360dp phone. */
@Composable
fun DadaShortcut(label: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .pressScale(interaction, pressedScale = 0.94f)
            .clip(DadaTheme.shapes.card)
            .clickable(interactionSource = interaction, indication = LocalIndication.current, role = Role.Button, onClick = onClick)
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
