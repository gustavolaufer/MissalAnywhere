package com.example.bibleanywhere.data

import com.example.bibleanywhere.data.cache.ReadingsCache
import com.example.bibleanywhere.data.model.DailyReadings
import java.time.Clock
import java.time.LocalDate

/**
 * Returns today's readings, preferring an on-disk cache so they are available offline.
 * A failed fetch is never written to the cache, and the cache is only used when it
 * matches today's date -- another day's readings are never shown as if they were today's.
 */
class ReadingsRepository(
    private val source: ReadingsSource,
    private val cache: ReadingsCache,
    private val clock: Clock = Clock.systemDefaultZone()
) {
    fun today(): LocalDate = LocalDate.now(clock)

    suspend fun loadTodayReadings(): DailyReadings {
        val today = today()
        cache.load(today)?.let { return it }
        val fetched = source.fetchReadings(today)
        cache.save(fetched)
        return fetched
    }
}
