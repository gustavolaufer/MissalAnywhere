package com.bestdatatable.missalanywhere.data.billing

enum class PurchaseOutcome {
    /** Payment completed; the purchase has been consumed and can be bought again. */
    PURCHASED,

    /** Payment is still being processed (e.g. a delayed payment method). */
    PENDING,

    /** The person backed out of the purchase flow. */
    CANCELLED,

    /** Billing could not complete the purchase (e.g. Play unavailable, item unavailable). */
    UNAVAILABLE
}
