package org.recitelabs.dadalink.feature.assistant

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.recitelabs.dadalink.feature.assistant.AnswerBlock.Lead
import org.recitelabs.dadalink.feature.assistant.AnswerBlock.Paragraph
import org.recitelabs.dadalink.feature.assistant.AnswerBlock.Sources
import org.recitelabs.dadalink.feature.assistant.AnswerBlock.Steps

class AnswerBlocksTest {
    @Test fun `splits a live style answer into lead, cards and sources`() = assertEquals(
        listOf(
            Lead("I'm so sorry this is happening to you."),
            Paragraph("It is not your fault."),
            Steps("When you are safe", listOf("Keep evidence. [2]", "Contact your embassy. [2]"), numbered = false),
            Paragraph("You do not have to face this alone."),
            Sources("Sources:\n[1] My employer took my passport\n[2] Abuse: what to do"),
        ),
        parseAnswer(
            """
            I'm so sorry this is happening to you. It is not your fault.

            ## When you are safe
            - Keep evidence. [2]

            - Contact your embassy. [2]

            You do not have to face this alone.

            Sources:
            [1] My employer took my passport
            [2] Abuse: what to do
            """.trimIndent(),
        ),
    )

    @Test fun `understands Amharic punctuation and numbered steps`() = assertEquals(
        listOf(
            Lead("ፓስፖርትሽ የአንቺ ነው።"),
            Paragraph("ይህ ያንቺ ጥፋት አይደለም።"),
            Steps("ምን ማድረግ ትችያለሽ", listOf("ጻፊው", "እርዳታ ጠይቂ"), numbered = true),
        ),
        parseAnswer("ፓስፖርትሽ የአንቺ ነው። ይህ ያንቺ ጥፋት አይደለም።\n\n**ምን ማድረግ ትችያለሽ**\n1. ጻፊው\n2. እርዳታ ጠይቂ"),
    )

    @Test fun `a long opening stays normal text`() {
        val long = "word ".repeat(30).trim() + "."
        assertEquals(listOf(Paragraph(long)), parseAnswer(long))
    }

    @Test fun `citations inside the text are not mistaken for the source list`() =
        assertTrue(parseAnswer("Call them:\n- the embassy [1]").none { it is Sources })

    @Test fun `no word is lost at any point of the stream`() {
        val full = "It is **yours**. Keep it.\n\n## Steps\n- One\n  more\n1. Two\n\n**Note**\n\nSources:\n[1] A"
        val words = Regex("[A-Za-z]+")
        for (end in 1..full.length) {
            val shown = parseAnswer(full.take(end)).joinToString(" ") {
                when (it) {
                    is Lead -> it.text
                    is Paragraph -> it.text
                    is Steps -> it.title.orEmpty() + " " + it.items.joinToString(" ")
                    is Sources -> it.text
                }
            }
            assertEquals(words.findAll(full.take(end)).map { it.value }.toList(), words.findAll(shown).map { it.value }.toList())
        }
    }
}
