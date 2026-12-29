package com.bestdatatable.missalanywhere.ui

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bestdatatable.missalanywhere.data.billing.PurchaseOutcome
import com.bestdatatable.missalanywhere.data.billing.SupportBillingClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SupportViewModel(
    private val billing: SupportBillingClient
) : ViewModel() {

    private val _uiState = MutableStateFlow<SupportUiState>(SupportUiState.Loading)
    val uiState: StateFlow<SupportUiState> = _uiState.asStateFlow()

    private var productsLoaded = false

    /** Call when the Support screen is first shown; cheap to call again on later visits. */
    fun loadProductsIfNeeded() {
        if (productsLoaded) return
        productsLoaded = true
        refresh()
    }

    fun refresh() {
        _uiState.value = SupportUiState.Loading
        viewModelScope.launch {
            val products = billing.loadProducts()
            _uiState.value = if (products.isEmpty()) {
                SupportUiState.Unavailable
            } else {
                SupportUiState.Available(products)
            }
        }
    }

    /** Call when the app returns to the foreground, regardless of which screen is showing. */
    fun onResume() {
        viewModelScope.launch { billing.consumeMissedPurchases() }
    }

    fun purchase(activity: Activity, productId: String) {
        val current = _uiState.value as? SupportUiState.Available ?: return
        if (current.isPurchasing) return
        _uiState.value = current.copy(isPurchasing = true, notice = null)
        viewModelScope.launch {
            val outcome = billing.purchase(activity, productId)
            val latest = _uiState.value as? SupportUiState.Available ?: return@launch
            _uiState.value = when (outcome) {
                PurchaseOutcome.PURCHASED -> latest.copy(isPurchasing = false, notice = SupportNotice.THANK_YOU)
                PurchaseOutcome.PENDING -> latest.copy(isPurchasing = false, notice = SupportNotice.PENDING)
                PurchaseOutcome.CANCELLED,
                PurchaseOutcome.UNAVAILABLE -> latest.copy(isPurchasing = false)
            }
        }
    }
}
