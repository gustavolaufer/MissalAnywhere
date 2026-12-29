package com.bestdatatable.missalanywhere.data.model

import java.time.LocalDate

data class Reading(
    val reference: String,
    val text: String
)

data class DailyReadings(
    val date: LocalDate,
    val liturgicalTitle: String,
    val firstReading: Reading,
    val psalm: Reading,
    val secondReading: Reading?,
    val gospel: Reading,
    /** Translation/rights credit line, in the reading's own language. Blank for some languages. */
    val attributionText: String?,
    val sourceUrl: String,
    val sourceLabel: String
)
