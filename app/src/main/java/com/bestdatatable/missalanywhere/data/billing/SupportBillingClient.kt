package com.bestdatatable.missalanywhere.data.billing

import android.app.Activity

/**
 * Billing behind a small interface, so the Support screen and its view model can be
 * tested without Google Play. Implemented by [GooglePlaySupportBillingClient].
 */
interface SupportBillingClient {
    /** Connects if needed and returns the purchasable products, or empty if unavailable. */
    suspend fun loadProducts(): List<SupportProduct>

    /** Launches the Play purchase flow for [productId] and suspends until a terminal outcome. */
    suspend fun purchase(activity: Activity, productId: String): PurchaseOutcome

    /** Finds and consumes any completed purchase this app missed (e.g. after a crash). */
    suspend fun consumeMissedPurchases()
}
