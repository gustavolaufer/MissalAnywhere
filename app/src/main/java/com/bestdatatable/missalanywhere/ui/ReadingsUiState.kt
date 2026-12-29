package com.bestdatatable.missalanywhere.ui

import com.bestdatatable.missalanywhere.data.model.DailyReadings

sealed interface ReadingsUiState {
    data object Loading : ReadingsUiState
    data class Success(val readings: DailyReadings) : ReadingsUiState
    data object Error : ReadingsUiState
}
