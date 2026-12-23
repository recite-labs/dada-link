package org.recitelabs.dadalink.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.recitelabs.dadalink.core.designsystem.theme.DadaTheme

/** One line of an article, already sorted into what it is. */
internal sealed interface MarkdownLine {
    val text: String

    data class Heading(override val text: String) : MarkdownLine
    data class Item(val marker: String, override val text: String) : MarkdownLine
    data class Paragraph(override val text: String) : MarkdownLine
}

/** Never drops words: anything it does not recognise stays a paragraph. */
internal fun parseMarkdown(text: String): List<MarkdownLine> = text.lines().map(String::trim).filter(String::isNotEmpty).map { line ->
    HEADING.matchEntire(line)?.let { return@map MarkdownLine.Heading(it.groupValues[1]) }
    NUMBERED.matchEntire(line)?.let { return@map MarkdownLine.Item(it.groupValues[1], it.groupValues[2]) }
    BULLET.matchEntire(line)?.let { return@map MarkdownLine.Item("•", it.groupValues[1]) }
    MarkdownLine.Paragraph(line)
}

/** An article body with real headings, and lists whose lines hang under their number or bullet. */
@Composable
fun MarkdownText(text: String, modifier: Modifier = Modifier) {
    val lines = remember(text) { parseMarkdown(text) }
    val colors = DadaTheme.colors
    val type = DadaTheme.typography
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        lines.forEach { line ->
            when (line) {
                is MarkdownLine.Heading -> Text(
                    simpleMarkdown(line.text),
                    style = type.title,
                    color = colors.ink,
                    modifier = Modifier.padding(top = 14.dp).semantics { heading() },
                )
                is MarkdownLine.Item -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(line.marker, style = type.body, fontWeight = FontWeight.Bold, color = colors.primary, modifier = Modifier.widthIn(min = 16.dp))
                    Text(simpleMarkdown(line.text), style = type.body, color = colors.ink)
                }
                is MarkdownLine.Paragraph -> Text(simpleMarkdown(line.text), style = type.body, color = colors.ink)
            }
        }
    }
}

private val HEADING = Regex("#{1,6}\\s+(.+)")
private val NUMBERED = Regex("(\\d{1,2})[.)]\\s+(.+)")
private val BULLET = Regex("[-*•]\\s+(.+)")
