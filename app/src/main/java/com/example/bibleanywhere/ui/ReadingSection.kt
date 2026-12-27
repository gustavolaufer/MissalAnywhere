package com.example.bibleanywhere.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.bibleanywhere.R
import com.example.bibleanywhere.data.model.DailyReadings
import com.example.bibleanywhere.data.model.Reading
import com.example.bibleanywhere.ui.theme.FirstReadingAccentDark
import com.example.bibleanywhere.ui.theme.FirstReadingAccentLight
import com.example.bibleanywhere.ui.theme.GospelAccentDark
import com.example.bibleanywhere.ui.theme.GospelAccentLight
import com.example.bibleanywhere.ui.theme.PsalmAccentDark
import com.example.bibleanywhere.ui.theme.PsalmAccentLight
import com.example.bibleanywhere.ui.theme.SecondReadingAccentDark
import com.example.bibleanywhere.ui.theme.SecondReadingAccentLight

enum class ReadingSection(val headingRes: Int) {
    FIRST(R.string.heading_first_reading),
    PSALM(R.string.heading_psalm),
    SECOND(R.string.heading_second_reading),
    GOSPEL(R.string.heading_gospel)
}

fun DailyReadings.readingFor(section: ReadingSection): Reading? = when (section) {
    ReadingSection.FIRST -> firstReading
    ReadingSection.PSALM -> psalm
    ReadingSection.SECOND -> secondReading
    ReadingSection.GOSPEL -> gospel
}

/** Sections that have a reading today, in reading order (Second reading omitted when absent). */
fun DailyReadings.availableSections(): List<ReadingSection> =
    ReadingSection.entries.filter { readingFor(it) != null }

/** The section read just before [section] today, or null if it's the first one. */
fun DailyReadings.previousSection(section: ReadingSection): ReadingSection? {
    val available = availableSections()
    val index = available.indexOf(section)
    return if (index > 0) available[index - 1] else null
}

/** The section read just after [section] today, or null if it's the last one. */
fun DailyReadings.nextSection(section: ReadingSection): ReadingSection? {
    val available = availableSections()
    val index = available.indexOf(section)
    return if (index in 0 until available.lastIndex) available[index + 1] else null
}

/** A consistent identity color per reading type, reused on the menu row and its reading screen. */
@Composable
fun ReadingSection.accentColor(): Color {
    val dark = isSystemInDarkTheme()
    return when (this) {
        ReadingSection.FIRST -> if (dark) FirstReadingAccentDark else FirstReadingAccentLight
        ReadingSection.PSALM -> if (dark) PsalmAccentDark else PsalmAccentLight
        ReadingSection.SECOND -> if (dark) SecondReadingAccentDark else SecondReadingAccentLight
        ReadingSection.GOSPEL -> if (dark) GospelAccentDark else GospelAccentLight
    }
}
