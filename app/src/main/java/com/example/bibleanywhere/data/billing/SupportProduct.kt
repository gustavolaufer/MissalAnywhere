package com.example.bibleanywhere.data.billing

/** A purchasable one-time support contribution, with the price Google Play returns. */
data class SupportProduct(
    val productId: String,
    val formattedPrice: String
)
