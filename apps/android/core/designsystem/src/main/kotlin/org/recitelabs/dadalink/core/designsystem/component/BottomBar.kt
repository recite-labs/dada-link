package org.recitelabs.dadalink.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme
import org.recitelabs.dadalink.core.designsystem.theme.InterFontFamily

data class BottomBarItem(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
)

/** Bottom navigation with the red SOS pill in the middle and the items split evenly around it. */
@Composable
fun DadaBottomBar(
    items: List<BottomBarItem>,
    selectedKey: String?,
    onSelect: (BottomBarItem) -> Unit,
    sosLabel: String,
    onSos: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val half = items.size / 2
    Surface(modifier = modifier.fillMaxWidth(), color = DadaTheme.colors.ground) {
        Column {
            HorizontalDivider(color = DadaTheme.colors.line)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .heightIn(min = 76.dp)
                    .padding(horizontal = 2.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.take(half).forEach { item ->
                    BottomItem(item, item.key == selectedKey, Modifier.weight(1f)) { onSelect(item) }
                }
                SosPill(label = sosLabel, onClick = onSos, width = 76.dp, height = 54.dp)
                items.drop(half).forEach { item ->
                    BottomItem(item, item.key == selectedKey, Modifier.weight(1f)) { onSelect(item) }
                }
            }
        }
    }
}

@Composable
private fun BottomItem(item: BottomBarItem, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = DadaTheme.colors
    val color by animateColorAsState(if (selected) colors.primary else colors.muted, label = "tab")
    val indicator by animateFloatAsState(if (selected) 1f else 0f, spring(stiffness = Spring.StiffnessMedium), label = "tabIndicator")
    Column(
        modifier = modifier
            .clip(DadaTheme.shapes.card)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .heightIn(min = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Box(
            modifier = Modifier
                .size(width = 56.dp, height = 32.dp)
                // Grows out from the icon instead of switching on.
                .drawBehind {
                    val width = size.width * (0.5f + 0.5f * indicator)
                    drawRoundRect(colors.tint, Offset((size.width - width) / 2, 0f), Size(width, size.height), CornerRadius(size.height / 2), alpha = indicator)
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(if (selected) item.selectedIcon else item.icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        }
        Text(
            text = item.label,
            style = DadaTheme.typography.caption,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Red SOS pill. It opens the SOS screen; only holding the button there sends an alert. */
@Composable
fun SosPill(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, width: Dp = 64.dp, height: Dp = 40.dp) {
    val colors = DadaTheme.colors
    Box(
        modifier = modifier
            .clip(DadaTheme.shapes.pill)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label }
            .heightIn(min = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(width, height).background(colors.sos, DadaTheme.shapes.pill), contentAlignment = Alignment.Center) {
            Text(
                text = "SOS",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (height > 48.dp) 19.sp else 15.sp,
                color = colors.onSos,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}
