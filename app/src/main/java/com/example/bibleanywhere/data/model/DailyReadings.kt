package com.example.bibleanywhere.data.model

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
    val copyrightText: String
)
