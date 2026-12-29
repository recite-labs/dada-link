package org.recitelabs.dadalink.core.designsystem.component

import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Test

class ThousandsTransformationTest {
    @Test fun `groups digits in threes`() {
        assertEquals(listOf("", "1", "400", "1,000", "89,500,000"), listOf("", "1", "400", "1000", "89500000").map(::groupThousands))
    }

    @Test fun `every cursor position survives the round trip`() {
        val shown = ThousandsTransformation.filter(AnnotatedString("1234567"))
        (0..7).forEach { assertEquals(it, shown.offsetMapping.transformedToOriginal(shown.offsetMapping.originalToTransformed(it))) }
        assertEquals(shown.text.length, shown.offsetMapping.originalToTransformed(7))
        assertEquals(7, shown.offsetMapping.transformedToOriginal(shown.text.length))
    }
}
