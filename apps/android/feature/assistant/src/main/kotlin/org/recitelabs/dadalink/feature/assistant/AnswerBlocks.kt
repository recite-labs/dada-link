package org.recitelabs.dadalink.feature.assistant

/** One visual piece of an answer. Dada writes plain Markdown; the screen gives each piece its own shape. */
internal sealed interface AnswerBlock {
    /** The short opening sentence, shown large so the answer is readable at a glance. */
    data class Lead(val text: String) : AnswerBlock

    data class Paragraph(val text: String) : AnswerBlock

    /** A list, shown as a card. [numbered] only when Dada numbered it herself. */
    data class Steps(val title: String?, val items: List<String>, val numbered: Boolean) : AnswerBlock

    /** Closing "Sources: [1] …" lines, whose numbers match the markers in the text. */
    data class Sources(val text: String) : AnswerBlock
}

/**
 * Splits an answer into blocks. Never drops words: anything it does not recognise stays a paragraph,
 * so it is safe to call on a half-streamed answer.
 */
internal fun parseAnswer(text: String): List<AnswerBlock> {
    val lines = text.lines()
    val sourcesAt = sourcesStart(lines)
    val blocks = mutableListOf<AnswerBlock>()
    val paragraph = mutableListOf<String>()
    var heading: String? = null
    var list: MutableList<String>? = null
    var numbered = false

    fun closeParagraph() {
        if (paragraph.isNotEmpty()) blocks += AnswerBlock.Paragraph(paragraph.joinToString("\n"))
        paragraph.clear()
    }

    fun closeHeading() {
        heading?.let { blocks += AnswerBlock.Paragraph("**$it**") }
        heading = null
    }

    fun closeList() {
        list?.let { blocks += AnswerBlock.Steps(heading, it.toList(), numbered) }
        if (list != null) heading = null
        list = null
    }

    for (raw in if (sourcesAt >= 0) lines.take(sourcesAt) else lines) {
        val line = raw.trim()
        val title = HEADING.matchEntire(line)?.groupValues?.get(1) ?: BOLD_LINE.matchEntire(line)?.groupValues?.get(1)
        val number = NUMBERED.matchEntire(line)?.groupValues?.get(1)
        val item = number ?: BULLET.matchEntire(line)?.groupValues?.get(1)
        when {
            line.isEmpty() -> closeParagraph() // lists may have blank lines between items
            title != null -> {
                closeParagraph()
                closeList()
                closeHeading()
                heading = title.trim().trimEnd(':', '፡')
            }
            item != null -> {
                closeParagraph()
                if (list != null && numbered != (number != null)) closeList()
                numbered = number != null
                list = (list ?: mutableListOf()).apply { add(item) }
            }
            raw.first().isWhitespace() && list != null -> list?.let { it[it.lastIndex] = it.last() + " " + line }
            else -> {
                closeList()
                closeHeading()
                paragraph += line
            }
        }
    }
    closeParagraph()
    closeList()
    closeHeading()
    if (sourcesAt >= 0) blocks += AnswerBlock.Sources(lines.drop(sourcesAt).filter(String::isNotBlank).joinToString("\n") { it.trim() })
    return withLead(blocks)
}

private fun withLead(blocks: List<AnswerBlock>): List<AnswerBlock> {
    val first = blocks.firstOrNull() as? AnswerBlock.Paragraph ?: return blocks
    val end = SENTENCE_END.find(first.text)?.range?.first?.plus(1) ?: first.text.length
    val lead = first.text.take(end)
    // Unbalanced bold would leave stray asterisks in both halves.
    if (lead.length > MAX_LEAD || lead.windowed(2).count { it == "**" } % 2 != 0) return blocks
    val rest = first.text.drop(end).trim()
    return listOf(AnswerBlock.Lead(lead.trim())) + listOfNotNull(rest.takeIf(String::isNotEmpty)?.let(AnswerBlock::Paragraph)) + blocks.drop(1)
}

/** Index of a trailing "Sources:" line that is followed only by "[1] title" lines, or -1. */
private fun sourcesStart(lines: List<String>): Int {
    var i = lines.lastIndex
    var found = false
    while (i >= 0 && (lines[i].isBlank() || CITATION_LINE.containsMatchIn(lines[i]))) {
        if (lines[i].isNotBlank()) found = true
        i--
    }
    val label = lines.getOrNull(i)?.trim()?.trim('*').orEmpty()
    return if (found && label.length <= MAX_LABEL && label.isNotEmpty() && label.last() in ":፡") i else -1
}

private const val MAX_LEAD = 90
private const val MAX_LABEL = 24
private val HEADING = Regex("#{1,6}\\s+(.+)")
private val BOLD_LINE = Regex("\\*\\*([^*]+)\\*\\*:?")
private val BULLET = Regex("[-*•]\\s+(.+)")
private val NUMBERED = Regex("\\d{1,2}[.)]\\s+(.+)")
private val CITATION_LINE = Regex("^\\s*[-*•]?\\s*\\[\\d+]")
private val SENTENCE_END = Regex("[.!?።፧](?=\\s)")
