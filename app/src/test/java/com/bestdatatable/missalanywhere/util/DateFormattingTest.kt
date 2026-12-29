package com.bestdatatable.missalanywhere.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class DateFormattingTest {

    @Test
    fun `formats date as a long English date`() {
        val date = LocalDate.of(2026, 12, 27)
        assertEquals("Sunday 27 December 2026", date.toLongEnglishDate())
    }

    @Test
    fun `formats date as a short English date`() {
        val date = LocalDate.of(2026, 12, 27)
        assertEquals("27 Dec 2026", date.toShortEnglishDate())
    }
}
