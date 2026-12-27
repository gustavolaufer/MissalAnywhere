package com.example.bibleanywhere.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibleanywhere.data.ReadingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class ReadingsViewModel(
    private val repository: ReadingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ReadingsUiState>(ReadingsUiState.Loading)
    val uiState: StateFlow<ReadingsUiState> = _uiState.asStateFlow()

    private var loadedForDate: LocalDate? = null

    init {
        load()
    }

    /** Call when the screen returns to the foreground; reloads if the date has moved on. */
    fun onResume() {
        if (repository.today() != loadedForDate) {
            load()
        }
    }

    fun retry() = load()

    private fun load() {
        // Set before the coroutine suspends so a resume effect firing right after
        // the initial load (same composition pass) doesn't trigger a second fetch.
        loadedForDate = repository.today()
        _uiState.value = ReadingsUiState.Loading
        viewModelScope.launch {
            runCatching { repository.loadTodayReadings() }
                .onSuccess { _uiState.value = ReadingsUiState.Success(it) }
                .onFailure {
                    loadedForDate = null
                    _uiState.value = ReadingsUiState.Error
                }
        }
    }
}
