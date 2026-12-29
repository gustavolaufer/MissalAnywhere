package com.bestdatatable.missalanywhere.data

import com.bestdatatable.missalanywhere.data.cache.ReadingsCache
import com.bestdatatable.missalanywhere.data.model.DailyReadings
import java.time.Clock
import java.time.LocalDate

/**
 * Returns a day's readings in a given language, preferring an on-disk cache so today's are
 * available offline. A failed fetch is never written to the cache, and the cache is only
 * ever used (read or written) for today's date -- another day's readings are never shown as
 * if they were today's, and browsing another date (or language) never clobbers today's
 * offline copy of the language it was last loaded in.
 */
class ReadingsRepository(
    private val source: ReadingsSource,
    private val cache: ReadingsCache,
    private val clock: Clock = Clock.systemDefaultZone()
) {
    fun today(): LocalDate = LocalDate.now(clock)

    suspend fun loadReadings(date: LocalDate, languageCode: String): DailyReadings {
        val isToday = date == today()
        if (isToday) {
            cache.load(date, languageCode)?.let { return it }
        }
        val fetched = source.fetchReadings(date, languageCode)
        if (isToday) {
            cache.save(fetched, languageCode)
        }
        return fetched
    }
}
