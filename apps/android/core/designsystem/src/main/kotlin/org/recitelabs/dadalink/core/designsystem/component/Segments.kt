package org.recitelabs.dadalink.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme

data class Segment(val label: String, val icon: ImageVector)

/**
 * Two to four choices side by side, icon over label, or stacked when large text would break their
 * words. The filled block slides to the chosen one.
 */
@Composable
fun DadaSegments(segments: List<Segment>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val colors = DadaTheme.colors
    val position by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "segment",
    )
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    BoxWithConstraints(modifier.fillMaxWidth().background(colors.surface, DadaTheme.shapes.card).padding(4.dp)) {
        val stacked = maxWidth / segments.size / LocalDensity.current.fontScale < MinSegmentWidth
        val block = Modifier
            .drawBehind {
                val slot = if (rtl && !stacked) segments.lastIndex - position else position
                val blockSize = if (stacked) Size(size.width, size.height / segments.size) else Size(size.width / segments.size, size.height)
                val topLeft = if (stacked) Offset(0f, blockSize.height * slot) else Offset(blockSize.width * slot, 0f)
                drawRoundRect(colors.primary, topLeft, blockSize, CornerRadius(12.dp.toPx()))
            }
            .selectableGroup()
        if (stacked) {
            Column(block.height(IntrinsicSize.Min)) {
                segments.forEachIndexed { index, segment ->
                    SegmentItem(index == selectedIndex, { onSelect(index) }, Modifier.weight(1f).fillMaxWidth()) { content ->
                        Row(
                            Modifier.heightIn(min = 52.dp).padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) { SegmentContent(segment, content) }
                    }
                }
            }
        } else {
            Row(block.height(IntrinsicSize.Min)) {
                segments.forEachIndexed { index, segment ->
                    SegmentItem(index == selectedIndex, { onSelect(index) }, Modifier.weight(1f).fillMaxHeight()) { content ->
                        Column(
                            Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(horizontal = 4.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                        ) { SegmentContent(segment, content) }
                    }
                }
            }
        }
    }
}

/** Room for the longest word of a label ("Something") at the normal text size. */
private val MinSegmentWidth = 78.dp

@Composable
private fun SegmentItem(selected: Boolean, onSelect: () -> Unit, modifier: Modifier, content: @Composable (Color) -> Unit) {
    val color by animateColorAsState(if (selected) DadaTheme.colors.onPrimary else DadaTheme.colors.ink, label = "segmentText")
    Box(
        modifier.clip(DadaTheme.shapes.small).selectable(selected = selected, role = Role.RadioButton, onClick = onSelect),
        contentAlignment = Alignment.CenterStart,
    ) { content(color) }
}

@Composable
private fun SegmentContent(segment: Segment, color: Color) {
    Icon(segment.icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
    Text(segment.label, style = DadaTheme.typography.caption, fontWeight = FontWeight.SemiBold, color = color, textAlign = TextAlign.Center)
}
