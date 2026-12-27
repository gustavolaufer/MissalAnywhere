package com.example.bibleanywhere.ui

import com.example.bibleanywhere.data.model.DailyReadings

sealed interface ReadingsUiState {
    data object Loading : ReadingsUiState
    data class Success(val readings: DailyReadings) : ReadingsUiState
    data object Error : ReadingsUiState
}
