package com.bestdatatable.missalanywhere.data.billing

/** The one-time product IDs configured in Play Console, kept in one place. */
object SupportProductIds {
    const val SMALL = "support_small"
    const val MEDIUM = "support_medium"
    const val LARGE = "support_large"

    val ALL = listOf(SMALL, MEDIUM, LARGE)
}
