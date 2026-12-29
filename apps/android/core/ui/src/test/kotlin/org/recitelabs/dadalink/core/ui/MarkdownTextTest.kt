package org.recitelabs.dadalink.core.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class MarkdownTextTest {
    @Test fun `sorts lines into headings, items and paragraphs without losing words`() {
        assertEquals(
            listOf(
                MarkdownLine.Heading("What you can do"),
                MarkdownLine.Item("1", "**Keep copies.** Take a photo."),
                MarkdownLine.Item("•", "Your embassy"),
                MarkdownLine.Paragraph("Call 911 now."),
                MarkdownLine.Paragraph("2015 was the year."),
            ),
            parseMarkdown("## What you can do\n\n1. **Keep copies.** Take a photo.\n- Your embassy\nCall 911 now.\n2015 was the year."),
        )
    }
}
