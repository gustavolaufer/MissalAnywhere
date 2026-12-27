package com.example.bibleanywhere.data

import com.example.bibleanywhere.data.model.DailyReadings
import java.time.LocalDate

/**
 * A source that can fetch a day's Mass readings. Implemented today by the Evangelizo feed;
 * a later version may add other sources or languages behind the same interface.
 */
interface ReadingsSource {
    suspend fun fetchReadings(date: LocalDate): DailyReadings
}
