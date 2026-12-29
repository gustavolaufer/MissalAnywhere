package com.bestdatatable.missalanywhere.ui

import com.bestdatatable.missalanywhere.data.billing.SupportProduct

sealed interface SupportUiState {
    data object Loading : SupportUiState
    data object Unavailable : SupportUiState
    data class Available(
        val products: List<SupportProduct>,
        val notice: SupportNotice? = null,
        val isPurchasing: Boolean = false
    ) : SupportUiState
}

enum class SupportNotice { THANK_YOU, PENDING }
