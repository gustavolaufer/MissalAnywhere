package com.bestdatatable.missalanywhere.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bestdatatable.missalanywhere.data.AppLanguage
import com.bestdatatable.missalanywhere.data.model.DailyReadings
import com.bestdatatable.missalanywhere.util.toLongLocalizedDate
import java.util.Locale

@Composable
fun ReadingsDetailContent(
    readings: DailyReadings,
    section: ReadingSection,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val reading = readings.readingFor(section) ?: return
    val accent = section.accentColor()
    // Keyed on the section so switching readings (via the menu or the prev/next bar)
    // always starts scrolled to the top, instead of keeping the old reading's scroll offset.
    val scrollState = rememberSaveable(section, saver = ScrollState.Saver) { ScrollState(0) }

    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Text(
            text = reading.reference,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = readings.date.toLongLocalizedDate(Locale.forLanguageTag(language.uiLocaleTag)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(20.dp))
        Text(
            text = reading.text,
            style = MaterialTheme.typography.bodyLarge.copy(
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.4f
            )
        )
    }
}
