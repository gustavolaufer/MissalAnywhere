package com.example.bibleanywhere.data.cache

import com.example.bibleanywhere.data.model.DailyReadings
import java.time.LocalDate

/** Persists the last successfully loaded day's readings so they can be shown offline. */
interface ReadingsCache {
    suspend fun load(date: LocalDate, languageCode: String): DailyReadings?
    suspend fun save(readings: DailyReadings, languageCode: String)
}
