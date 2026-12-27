package com.example.bibleanywhere.data

import com.example.bibleanywhere.data.cache.ReadingsCache
import com.example.bibleanywhere.data.model.DailyReadings
import com.example.bibleanywhere.data.model.Reading
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private fun sampleReadings(date: LocalDate) = DailyReadings(
    date = date,
    liturgicalTitle = "Some Feast",
    firstReading = Reading("Book of Genesis 1,1", "In the beginning..."),
    psalm = Reading("Psalm 1", "Blessed is the one..."),
    secondReading = null,
    gospel = Reading("Gospel of Luke 1,1", "Since many have undertaken..."),
    copyrightText = "Copyright © Confraternity of Christian Doctrine, USCCB"
)

private class FakeReadingsSource(
    private val onFetch: suspend (LocalDate) -> DailyReadings
) : ReadingsSource {
    var callCount = 0
        private set

    override suspend fun fetchReadings(date: LocalDate): DailyReadings {
        callCount++
        return onFetch(date)
    }
}

private class FakeReadingsCache : ReadingsCache {
    private val store = mutableMapOf<LocalDate, DailyReadings>()
    var saveCallCount = 0
        private set

    override suspend fun load(date: LocalDate): DailyReadings? = store[date]

    override suspend fun save(readings: DailyReadings) {
        saveCallCount++
        store[readings.date] = readings
    }
}

class ReadingsRepositoryTest {

    @Test
    fun `today uses the Brisbane local date, not the UTC date`() {
        // 2026-12-26 14:30 UTC is already 2026-12-27 00:30 in Australia/Brisbane (UTC+10, no DST).
        val fixedInstant = Instant.parse("2026-12-26T14:30:00Z")
        val brisbaneClock = Clock.fixed(fixedInstant, ZoneId.of("Australia/Brisbane"))
        val repository = ReadingsRepository(
            source = FakeReadingsSource { sampleReadings(it) },
            cache = FakeReadingsCache(),
            clock = brisbaneClock
        )

        val today = repository.today()

        assertEquals(LocalDate.of(2026, 12, 27), today)
        assertNotEquals(LocalDate.of(2026, 12, 26), today)
    }

    @Test
    fun `a failed fetch is never saved to the cache`() = runTest {
        val source = FakeReadingsSource { throw RuntimeException("network error") }
        val cache = FakeReadingsCache()
        val repository = ReadingsRepository(
            source = source,
            cache = cache,
            clock = Clock.fixed(Instant.parse("2026-12-27T00:00:00Z"), ZoneId.of("Australia/Brisbane"))
        )

        var threw = false
        try {
            repository.loadReadings(repository.today())
        } catch (expected: RuntimeException) {
            threw = true
        }

        assertTrue("expected the failure to propagate", threw)
        assertEquals(0, cache.saveCallCount)
    }

    @Test
    fun `a successful fetch is saved to the cache`() = runTest {
        val clock = Clock.fixed(Instant.parse("2026-12-27T00:00:00Z"), ZoneId.of("Australia/Brisbane"))
        val cache = FakeReadingsCache()
        val repository = ReadingsRepository(
            source = FakeReadingsSource { sampleReadings(it) },
            cache = cache,
            clock = clock
        )

        val result = repository.loadReadings(repository.today())

        assertEquals(repository.today(), result.date)
        assertEquals(1, cache.saveCallCount)
    }

    @Test
    fun `cached readings for today are returned without calling the source`() = runTest {
        val clock = Clock.fixed(Instant.parse("2026-12-27T00:00:00Z"), ZoneId.of("Australia/Brisbane"))
        val today = LocalDate.now(clock)
        val cache = FakeReadingsCache()
        cache.save(sampleReadings(today))
        val source = FakeReadingsSource { throw AssertionError("source should not be called when cache has today's readings") }
        val repository = ReadingsRepository(source = source, cache = cache, clock = clock)

        val result = repository.loadReadings(today)

        assertEquals(today, result.date)
        assertEquals(0, source.callCount)
        assertFalse(cache.saveCallCount > 1)
    }

    @Test
    fun `a date other than today is neither read from nor written to the cache`() = runTest {
        val clock = Clock.fixed(Instant.parse("2026-12-27T00:00:00Z"), ZoneId.of("Australia/Brisbane"))
        val today = LocalDate.now(clock)
        val otherDate = today.minusDays(5)
        val cache = FakeReadingsCache()
        // If the cache were consulted for a non-today date, this stale entry would be returned.
        cache.save(sampleReadings(otherDate).copy(liturgicalTitle = "Stale cached title"))
        val saveCallCountAfterSeeding = cache.saveCallCount
        val source = FakeReadingsSource { sampleReadings(it) }
        val repository = ReadingsRepository(source = source, cache = cache, clock = clock)

        val result = repository.loadReadings(otherDate)

        assertEquals(1, source.callCount)
        assertEquals("Some Feast", result.liturgicalTitle)
        assertEquals("fetching a non-today date must not write to the cache", saveCallCountAfterSeeding, cache.saveCallCount)
    }
}
