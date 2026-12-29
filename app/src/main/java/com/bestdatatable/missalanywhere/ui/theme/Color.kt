package com.bestdatatable.missalanywhere.ui.theme

import androidx.compose.ui.graphics.Color

// Base Material 3 roles -- a deep indigo/blue scheme (used when dynamic color
// isn't available, i.e. Android < 12 or disabled).
val PrimaryLight = Color(0xFF3A5A9B)
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFD8E2FF)
val OnPrimaryContainerLight = Color(0xFF001B3F)
val SecondaryLight = Color(0xFF5B6B8C)
val OnSecondaryLight = Color(0xFFFFFFFF)
val TertiaryLight = Color(0xFF7A5789)
val OnTertiaryLight = Color(0xFFFFFFFF)
val BackgroundLight = Color(0xFFFFFBFF)
val OnBackgroundLight = Color(0xFF1B1B1F)
val SurfaceVariantLight = Color(0xFFE1E2EC)
val OnSurfaceVariantLight = Color(0xFF44474F)
val ErrorLight = Color(0xFFBA1A1A)
val OnErrorLight = Color(0xFFFFFFFF)

val PrimaryDark = Color(0xFFAEC6FF)
val OnPrimaryDark = Color(0xFF052E6B)
val PrimaryContainerDark = Color(0xFF1E4785)
val OnPrimaryContainerDark = Color(0xFFD8E2FF)
val SecondaryDark = Color(0xFFC3C6DD)
val OnSecondaryDark = Color(0xFF2C3350)
val TertiaryDark = Color(0xFFE6BBF4)
val OnTertiaryDark = Color(0xFF45294F)
val BackgroundDark = Color(0xFF121318)
val OnBackgroundDark = Color(0xFFE3E2E9)
val SurfaceVariantDark = Color(0xFF44474F)
val OnSurfaceVariantDark = Color(0xFFC4C6D0)
val ErrorDark = Color(0xFFFFB4AB)
val OnErrorDark = Color(0xFF690005)

// Per-reading accent colors: a consistent identity color for each of the four
// reading types, reused on the menu rows and on the reading screen. Chosen for
// contrast against both light and dark surfaces (used as text/accent, not as a
// background), not just decoration -- e.g. the Gospel's rose tone echoes the
// "red letter" tradition of highlighting Christ's words.
val FirstReadingAccentLight = Color(0xFF8A6D00) // amber/gold
val FirstReadingAccentDark = Color(0xFFE9C36B)
val PsalmAccentLight = Color(0xFF136C5E) // teal/green
val PsalmAccentDark = Color(0xFF80D5C3)
val SecondReadingAccentLight = Color(0xFF4F5BAE) // indigo/violet
val SecondReadingAccentDark = Color(0xFFBEC2FF)
val GospelAccentLight = Color(0xFFA6324B) // deep rose/red
val GospelAccentDark = Color(0xFFFFB2BE)
