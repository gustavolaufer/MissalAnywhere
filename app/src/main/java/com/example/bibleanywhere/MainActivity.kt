package com.example.bibleanywhere

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bibleanywhere.data.ReadingsRepository
import com.example.bibleanywhere.data.cache.FileReadingsCache
import com.example.bibleanywhere.data.evangelizo.EvangelizoReadingsSource
import com.example.bibleanywhere.ui.ReadingsScreen
import com.example.bibleanywhere.ui.ReadingsViewModel
import com.example.bibleanywhere.ui.theme.BibleAnywhereTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BibleAnywhereTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val viewModel: ReadingsViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer {
                                ReadingsViewModel(
                                    ReadingsRepository(
                                        source = EvangelizoReadingsSource(),
                                        cache = FileReadingsCache(applicationContext)
                                    )
                                )
                            }
                        }
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                        viewModel.onResume()
                    }
                    ReadingsScreen(
                        uiState = uiState,
                        onRetry = viewModel::retry,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
