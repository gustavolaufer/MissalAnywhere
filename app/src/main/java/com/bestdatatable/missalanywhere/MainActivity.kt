package com.bestdatatable.missalanywhere

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bestdatatable.missalanywhere.data.ReadingsRepository
import com.bestdatatable.missalanywhere.data.billing.GooglePlaySupportBillingClient
import com.bestdatatable.missalanywhere.data.cache.FileReadingsCache
import com.bestdatatable.missalanywhere.data.evangelizo.EvangelizoReadingsSource
import com.bestdatatable.missalanywhere.data.settings.AppPreferences
import com.bestdatatable.missalanywhere.ui.ReadingsScreen
import com.bestdatatable.missalanywhere.ui.ReadingsViewModel
import com.bestdatatable.missalanywhere.ui.SupportViewModel
import com.bestdatatable.missalanywhere.ui.theme.MissalAnywhereTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MissalAnywhereTheme {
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
