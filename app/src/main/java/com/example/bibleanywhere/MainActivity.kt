package com.example.bibleanywhere

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bibleanywhere.data.ReadingsRepository
import com.example.bibleanywhere.data.billing.GooglePlaySupportBillingClient
import com.example.bibleanywhere.data.cache.FileReadingsCache
import com.example.bibleanywhere.data.evangelizo.EvangelizoReadingsSource
import com.example.bibleanywhere.data.settings.AppPreferences
import com.example.bibleanywhere.ui.ReadingsScreen
import com.example.bibleanywhere.ui.ReadingsViewModel
import com.example.bibleanywhere.ui.SupportViewModel
import com.example.bibleanywhere.ui.theme.BibleAnywhereTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BibleAnywhereTheme {
                val viewModel: ReadingsViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            ReadingsViewModel(
                                repository = ReadingsRepository(
                                    source = EvangelizoReadingsSource(),
                                    cache = FileReadingsCache(applicationContext)
                                ),
                                preferences = AppPreferences(applicationContext)
                            )
                        }
                    }
                )
                val supportViewModel: SupportViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            SupportViewModel(GooglePlaySupportBillingClient(applicationContext))
                        }
                    }
                )
                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                    viewModel.onResume()
                    supportViewModel.onResume()
                }
                ReadingsScreen(
                    viewModel = viewModel,
                    supportViewModel = supportViewModel,
                    activity = this
                )
            }
        }
    }
}
