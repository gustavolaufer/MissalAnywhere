package com.example.bibleanywhere.data

import com.example.bibleanywhere.data.cache.ReadingsCache
import com.example.bibleanywhere.data.model.DailyReadings
import java.time.Clock
import java.time.LocalDate

/**
 * Returns a day's readings, preferring an on-disk cache so today's are available offline.
 * A failed fetch is never written to the cache, and the cache is only ever used (read or
 * written) for today's date -- another day's readings are never shown as if they were
 * today's, and browsing another date never clobbers today's offline copy.
 */
class ReadingsRepository(
    private val source: ReadingsSource,
    private val cache: ReadingsCache,
    private val clock: Clock = Clock.systemDefaultZone()
) {
    fun today(): LocalDate = LocalDate.now(clock)

    suspend fun loadReadings(date: LocalDate): DailyReadings {
        val isToday = date == today()
        if (isToday) {
            cache.load(date)?.let { return it }
        }
        val fetched = source.fetchReadings(date)
        if (isToday) {
            cache.save(fetched)
        }
        return fetched
    }
}
