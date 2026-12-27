package com.example.bibleanywhere.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val LONG_ENGLISH_DATE_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.ENGLISH)

/** e.g. "Sunday 27 December 2026" */
fun LocalDate.toLongEnglishDate(): String = format(LONG_ENGLISH_DATE_FORMAT)
