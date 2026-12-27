package com.example.bibleanywhere.ui

import com.example.bibleanywhere.data.billing.SupportProduct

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
