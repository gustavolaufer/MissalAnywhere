package com.bestdatatable.missalanywhere.ui

import com.bestdatatable.missalanywhere.data.model.DailyReadings
import com.bestdatatable.missalanywhere.data.model.Reading
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

private fun readings(hasSecond: Boolean) = DailyReadings(
    date = LocalDate.of(2026, 12, 27),
    liturgicalTitle = "Some Feast",
    firstReading = Reading("Genesis 1,1", "..."),
    psalm = Reading("Psalm 1", "..."),
    secondReading = if (hasSecond) Reading("Hebrews 1,1", "...") else null,
    gospel = Reading("Luke 1,1", "..."),
    attributionText = "Copyright © Confraternity of Christian Doctrine, USCCB",
    sourceUrl = "https://dailygospel.org",
    sourceLabel = "dailygospel.org"
)

class ReadingSectionTest {

    @Test
    fun `all four sections available when there is a second reading`() {
        assertEquals(
            listOf(ReadingSection.FIRST, ReadingSection.PSALM, ReadingSection.SECOND, ReadingSection.GOSPEL),
            readings(hasSecond = true).availableSections()
        )
    }

    @Test
    fun `second reading section is skipped when absent`() {
        assertEquals(
            listOf(ReadingSection.FIRST, ReadingSection.PSALM, ReadingSection.GOSPEL),
            readings(hasSecond = false).availableSections()
        )
    }

    @Test
    fun `previous of gospel is second reading when present`() {
        assertEquals(ReadingSection.SECOND, readings(hasSecond = true).previousSection(ReadingSection.GOSPEL))
    }

    @Test
    fun `previous of gospel is psalm when there is no second reading`() {
        assertEquals(ReadingSection.PSALM, readings(hasSecond = false).previousSection(ReadingSection.GOSPEL))
    }

    @Test
    fun `first reading has no previous section`() {
        assertNull(readings(hasSecond = true).previousSection(ReadingSection.FIRST))
    }

    @Test
    fun `next of first reading is psalm`() {
        assertEquals(ReadingSection.PSALM, readings(hasSecond = true).nextSection(ReadingSection.FIRST))
    }

    @Test
    fun `next of psalm is gospel when there is no second reading`() {
        assertEquals(ReadingSection.GOSPEL, readings(hasSecond = false).nextSection(ReadingSection.PSALM))
    }

    @Test
    fun `gospel has no next section`() {
        assertNull(readings(hasSecond = true).nextSection(ReadingSection.GOSPEL))
    }
}
