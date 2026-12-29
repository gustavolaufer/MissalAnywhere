package com.bestdatatable.missalanywhere.data

import com.bestdatatable.missalanywhere.data.cache.ReadingsCache
import com.bestdatatable.missalanywhere.data.model.DailyReadings
import com.bestdatatable.missalanywhere.data.model.Reading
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

private const val ENGLISH = "AM"
private const val PORTUGUESE = "PT"

private fun sampleReadings(date: LocalDate) = DailyReadings(
    date = date,
    liturgicalTitle = "Some Feast",
    firstReading = Reading("Book of Genesis 1,1", "In the beginning..."),
    psalm = Reading("Psalm 1", "Blessed is the one..."),
    secondReading = null,
    gospel = Reading("Gospel of Luke 1,1", "Since many have undertaken..."),
    attributionText = "Copyright © Confraternity of Christian Doctrine, USCCB",
    sourceUrl = "https://dailygospel.org",
    sourceLabel = "dailygospel.org"
)

private class FakeReadingsSource(
    private val onFetch: suspend (LocalDate, String) -> DailyReadings
) : ReadingsSource {
    var callCount = 0
        private set

    override suspend fun fetchReadings(date: LocalDate, languageCode: String): DailyReadings {
        callCount++
        return onFetch(date, languageCode)
    }
}

private class FakeReadingsCache : ReadingsCache {
    private val store = mutableMapOf<Pair<LocalDate, String>, DailyReadings>()
    var saveCallCount = 0
        private set

    override suspend fun load(date: LocalDate, languageCode: String): DailyReadings? = store[date to languageCode]

    override suspend fun save(readings: DailyReadings, languageCode: String) {
        saveCallCount++
        store[readings.date to languageCode] = readings
    }
}

class ReadingsRepositoryTest {

    @Test
    fun `today uses the Brisbane local date, not the UTC date`() {
        // 2026-12-26 14:30 UTC is already 2026-12-27 00:30 in Australia/Brisbane (UTC+10, no DST).
        val fixedInstant = Instant.parse("2026-12-26T14:30:00Z")
        val brisbaneClock = Clock.fixed(fixedInstant, ZoneId.of("Australia/Brisbane"))
        val repository = ReadingsRepository(
            source = FakeReadingsSource { date, _ -> sampleReadings(date) },
            cache = FakeReadingsCache(),
            clock = brisbaneClock
        )

        val today = repository.today()

        assertEquals(LocalDate.of(2026, 12, 27), today)
        assertNotEquals(LocalDate.of(2026, 12, 26), today)
    }

    @Test
    fun `a failed fetch is never saved to the cache`() = runTest {
        val source = FakeReadingsSource { _, _ -> throw RuntimeException("network error") }
        val cache = FakeReadingsCache()
        val repository = ReadingsRepository(
            source = source,
            cache = cache,
            clock = Clock.fixed(Instant.parse("2026-12-27T00:00:00Z"), ZoneId.of("Australia/Brisbane"))
        )

        var threw = false
        try {
            repository.loadReadings(repository.today(), ENGLISH)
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
            source = FakeReadingsSource { date, _ -> sampleReadings(date) },
            cache = cache,
            clock = clock
        )

        val result = repository.loadReadings(repository.today(), ENGLISH)

        assertEquals(repository.today(), result.date)
        assertEquals(1, cache.saveCallCount)
    }

    @Test
    fun `cached readings for today are returned without calling the source`() = runTest {
        val clock = Clock.fixed(Instant.parse("2026-12-27T00:00:00Z"), ZoneId.of("Australia/Brisbane"))
        val today = LocalDate.now(clock)
        val cache = FakeReadingsCache()
        cache.save(sampleReadings(today), ENGLISH)
        val source = FakeReadingsSource { _, _ ->
            throw AssertionError("source should not be called when cache has today's readings")
        }
        val repository = ReadingsRepository(source = source, cache = cache, clock = clock)

        val result = repository.loadReadings(today, ENGLISH)

        assertEquals(today, result.date)
        assertEquals(0, source.callCount)
        assertFalse(cache.saveCallCount > 1)
    }

    @Test
    fun `switching language on the same day is a cache miss, not stale content in the old language`() = runTest {
        val clock = Clock.fixed(Instant.parse("2026-12-27T00:00:00Z"), ZoneId.of("Australia/Brisbane"))
        val today = LocalDate.now(clock)
        val cache = FakeReadingsCache()
        cache.save(sampleReadings(today).copy(liturgicalTitle = "English title"), ENGLISH)
        val source = FakeReadingsSource { date, language ->
            sampleReadings(date).copy(liturgicalTitle = "Title in $language")
        }
        val repository = ReadingsRepository(source = source, cache = cache, clock = clock)

        val result = repository.loadReadings(today, PORTUGUESE)

        assertEquals(1, source.callCount)
        assertEquals("Title in $PORTUGUESE", result.liturgicalTitle)
    }

    @Test
    fun `a date other than today is neither read from nor written to the cache`() = runTest {
        val clock = Clock.fixed(Instant.parse("2026-12-27T00:00:00Z"), ZoneId.of("Australia/Brisbane"))
        val today = LocalDate.now(clock)
        val otherDate = today.minusDays(5)
        val cache = FakeReadingsCache()
        // If the cache were consulted for a non-today date, this stale entry would be returned.
        cache.save(sampleReadings(otherDate).copy(liturgicalTitle = "Stale cached title"), ENGLISH)
        val saveCallCountAfterSeeding = cache.saveCallCount
        val source = FakeReadingsSource { date, _ -> sampleReadings(date) }
        val repository = ReadingsRepository(source = source, cache = cache, clock = clock)

        val result = repository.loadReadings(otherDate, ENGLISH)

        assertEquals(1, source.callCount)
        assertEquals("Some Feast", result.liturgicalTitle)
        assertEquals("fetching a non-today date must not write to the cache", saveCallCountAfterSeeding, cache.saveCallCount)
    }
}
