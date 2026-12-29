package com.bestdatatable.missalanywhere.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bestdatatable.missalanywhere.R
import com.bestdatatable.missalanywhere.util.withLocale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingsScreen(
    viewModel: ReadingsViewModel,
    supportViewModel: SupportViewModel,
    activity: Activity,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val fontSizeLevel by viewModel.fontSizeLevel.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()

    BackHandler(enabled = screen != Screen.Menu) {
        viewModel.backToMenu()
    }

    val successState = uiState as? ReadingsUiState.Success

    val density = LocalDensity.current
    val baseContext = LocalContext.current
    val localizedContext = remember(baseContext, selectedLanguage) {
        baseContext.withLocale(selectedLanguage.uiLocaleTag)
    }
    val layoutDirection = if (selectedLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val backArrow = if (selectedLanguage.isRtl) "→" else "←"

    CompositionLocalProvider(
        LocalDensity provides Density(density.density, fontScale = density.fontScale * fontSizeLevel.scale),
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedContext.resources.configuration,
        LocalLayoutDirection provides layoutDirection
    ) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = when (val current = screen) {
                                Screen.Menu -> stringResource(R.string.app_name)
                                is Screen.Content -> stringResource(current.section.headingRes)
                                Screen.Support -> stringResource(R.string.support_title)
                            }
                        )
                    },
                    navigationIcon = {
                        if (screen != Screen.Menu) {
                            IconButton(onClick = { viewModel.backToMenu() }) {
                                Text(backArrow, style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                )
            },
            bottomBar = {
                val currentScreen = screen
                if (currentScreen is Screen.Content && successState != null) {
                    val previous = successState.readings.previousSection(currentScreen.section)
                    val next = successState.readings.nextSection(currentScreen.section)
                    if (previous != null || next != null) {
                        BottomAppBar {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (previous != null) {
                                    TextButton(onClick = { viewModel.openReading(previous) }) {
                                        Text("‹ " + stringResource(previous.headingRes))
                                    }
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }
                                if (next != null) {
                                    TextButton(onClick = { viewModel.openReading(next) }) {
                                        Text(stringResource(next.headingRes) + " ›")
                                    }
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                color = MaterialTheme.colorScheme.background
            ) {
                when (val currentScreen = screen) {
                    Screen.Menu -> when (val currentUiState = uiState) {
                        ReadingsUiState.Loading -> LoadingContent(Modifier.fillMaxSize())
                        ReadingsUiState.Error -> ErrorContent(
                            onRetry = viewModel::retry,
                            modifier = Modifier.fillMaxSize()
                        )
                        is ReadingsUiState.Success -> ReadingsMenuContent(
                            readings = currentUiState.readings,
                            selectedDate = selectedDate,
                            today = viewModel.today(),
                            fontSizeLevel = fontSizeLevel,
                            selectedLanguage = selectedLanguage,
                            onDateSelected = viewModel::selectDate,
                            onFontSizeSelected = viewModel::setFontSizeLevel,
                            onLanguageSelected = viewModel::selectLanguage,
                            onOpenReading = viewModel::openReading,
                            onSupportClick = viewModel::openSupport,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    is Screen.Content -> successState?.let { success ->
                        ReadingsDetailContent(
                            readings = success.readings,
                            section = currentScreen.section,
                            language = selectedLanguage,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Screen.Support -> SupportScreen(
                        viewModel = supportViewModel,
                        activity = activity,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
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
