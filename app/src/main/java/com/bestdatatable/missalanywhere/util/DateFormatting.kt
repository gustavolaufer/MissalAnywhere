package com.bestdatatable.missalanywhere.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val SHORT_ENGLISH_DATE_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

/** e.g. "Sunday 27 December 2026" */
fun LocalDate.toLongEnglishDate(): String = toLongLocalizedDate(Locale.ENGLISH)

/** The date written out in full, in the given UI locale's own weekday/month names. */
fun LocalDate.toLongLocalizedDate(locale: Locale): String =
    format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", locale))

/** e.g. "27 Dec 2026" -- used for the compact date picker control. */
fun LocalDate.toShortEnglishDate(): String = format(SHORT_ENGLISH_DATE_FORMAT)
