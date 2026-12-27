package com.example.bibleanywhere.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.bibleanywhere.R
import com.example.bibleanywhere.data.model.DailyReadings
import com.example.bibleanywhere.data.model.Reading
import com.example.bibleanywhere.util.toLongEnglishDate

@Composable
fun ReadingsScreen(
    uiState: ReadingsUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        when (uiState) {
            is ReadingsUiState.Loading -> LoadingContent(modifier = Modifier.fillMaxSize())
            is ReadingsUiState.Error -> ErrorContent(onRetry = onRetry, modifier = Modifier.fillMaxSize())
            is ReadingsUiState.Success -> ReadingsContent(
                readings = uiState.readings,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorContent(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.error_message),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text(stringResource(R.string.retry_button))
        }
    }
}

@Composable
private fun ReadingsContent(readings: DailyReadings, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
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
        Spacer(Modifier.height(24.dp))

        ReadingSection(
            heading = stringResource(R.string.heading_first_reading),
            reading = readings.firstReading
        )
        ReadingSection(
            heading = stringResource(R.string.heading_psalm),
            reading = readings.psalm
        )
        readings.secondReading?.let { secondReading ->
            ReadingSection(
                heading = stringResource(R.string.heading_second_reading),
                reading = secondReading
            )
        }
        ReadingSection(
            heading = stringResource(R.string.heading_gospel),
            reading = readings.gospel
        )

        FooterCredit(copyrightText = readings.copyrightText)
    }
}

@Composable
private fun ReadingSection(heading: String, reading: Reading, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(bottom = 28.dp)) {
        Text(
            text = heading,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = reading.reference,
            style = MaterialTheme.typography.titleSmall,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = reading.text,
            style = MaterialTheme.typography.bodyLarge.copy(
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.4f
            )
        )
    }
}

@Composable
private fun FooterCredit(copyrightText: String, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val linkUrl = stringResource(R.string.footer_link_url)
    Column(modifier = modifier) {
        HorizontalDivider()
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.footer_credit),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable { uriHandler.openUri(linkUrl) }
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = copyrightText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
