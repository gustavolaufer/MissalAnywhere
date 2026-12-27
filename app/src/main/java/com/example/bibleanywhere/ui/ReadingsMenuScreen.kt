package com.example.bibleanywhere.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bibleanywhere.R
import com.example.bibleanywhere.data.model.DailyReadings
import com.example.bibleanywhere.data.settings.FontSizeLevel
import com.example.bibleanywhere.util.toLongEnglishDate
import java.time.LocalDate

@Composable
fun ReadingsMenuContent(
    readings: DailyReadings,
    selectedDate: LocalDate,
    today: LocalDate,
    fontSizeLevel: FontSizeLevel,
    onDateSelected: (LocalDate) -> Unit,
    onFontSizeSelected: (FontSizeLevel) -> Unit,
    onOpenReading: (ReadingSection) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        DateSelector(
            selectedDate = selectedDate,
            minDate = today.minusDays(30),
            maxDate = today.plusDays(30),
            onDateSelected = onDateSelected,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(4.dp))
        LanguageRow()
        Spacer(Modifier.height(4.dp))
        FontSizeRow(selected = fontSizeLevel, onSelect = onFontSizeSelected)

        Spacer(Modifier.height(20.dp))
        Text(
            text = readings.date.toLongEnglishDate(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = readings.liturgicalTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))

        ReadingRow(
            section = ReadingSection.FIRST,
            reference = readings.firstReading.reference,
            onClick = { onOpenReading(ReadingSection.FIRST) }
        )
        Spacer(Modifier.height(12.dp))
        ReadingRow(
            section = ReadingSection.PSALM,
            reference = readings.psalm.reference,
            onClick = { onOpenReading(ReadingSection.PSALM) }
        )
        readings.secondReading?.let { secondReading ->
            Spacer(Modifier.height(12.dp))
            ReadingRow(
                section = ReadingSection.SECOND,
                reference = secondReading.reference,
                onClick = { onOpenReading(ReadingSection.SECOND) }
            )
        }
        Spacer(Modifier.height(12.dp))
        ReadingRow(
            section = ReadingSection.GOSPEL,
            reference = readings.gospel.reference,
            onClick = { onOpenReading(ReadingSection.GOSPEL) }
        )

        Spacer(Modifier.height(28.dp))
        FooterCredit(copyrightText = readings.copyrightText)
    }
}

@Composable
private fun LanguageRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.language_label),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.language_english),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun FontSizeRow(
    selected: FontSizeLevel,
    onSelect: (FontSizeLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.font_size_label),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(8.dp))
        FontSizeLevel.entries.forEach { level ->
            val isSelected = level == selected
            Surface(
                onClick = { onSelect(level) },
                shape = CircleShape,
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Text(
                    text = "A",
                    fontSize = (14 + level.ordinal * 3).sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ReadingRow(
    section: ReadingSection,
    reference: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = section.accentColor()
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = accent,
                shape = RoundedCornerShape(2.dp),
                modifier = Modifier
                    .width(4.dp)
                    .height(36.dp)
            ) {}
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(section.headingRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Text(
                    text = reference,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "›",
                style = MaterialTheme.typography.headlineSmall,
                color = accent
            )
        }
    }
}

@Composable
private fun FooterCredit(copyrightText: String, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val linkUrl = stringResource(R.string.footer_link_url)
    Column(modifier = modifier) {
        HorizontalDivider()
        Spacer(Modifier.height(12.dp))
        Surface(
            onClick = { uriHandler.openUri(linkUrl) },
            color = Color.Transparent
        ) {
            Text(
                text = stringResource(R.string.footer_credit),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = copyrightText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
