package com.bestdatatable.missalanywhere.data

import com.bestdatatable.missalanywhere.data.model.DailyReadings
import java.time.LocalDate

/**
 * A source that can fetch a day's Mass readings in a given language. Implemented today by
 * the Evangelizo feed; a later version may add other sources behind the same interface.
 * [languageCode] is a source-specific language identifier (for Evangelizo, [AppLanguage.feedCode]).
 */
interface ReadingsSource {
    suspend fun fetchReadings(date: LocalDate, languageCode: String): DailyReadings
}
