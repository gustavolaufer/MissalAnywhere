package com.bestdatatable.missalanywhere.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClient.ProductType
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Wraps the Play Billing Library behind [SupportBillingClient]. One instance is kept for
 * the app's lifetime; it reconnects automatically and is safe to call from any screen.
 */
class GooglePlaySupportBillingClient(context: Context) : SupportBillingClient {

    private val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pendingOutcomes = mutableMapOf<String, CompletableDeferred<PurchaseOutcome>>()
    private var productDetailsById: Map<String, ProductDetails> = emptyMap()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingResponseCode.OK -> {
                purchases?.forEach { purchase -> handleUpdatedPurchase(purchase) }
            }
            BillingResponseCode.USER_CANCELED -> {
                completeAllPending(PurchaseOutcome.CANCELLED)
            }
            else -> {
                completeAllPending(PurchaseOutcome.UNAVAILABLE)
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .enableAutoServiceReconnection()
        .build()

    @Suppress("DEPRECATION")
    private fun handleUpdatedPurchase(purchase: Purchase) {
        val outcome = when (purchase.purchaseState) {
            Purchase.PurchaseState.PURCHASED -> PurchaseOutcome.PURCHASED
            Purchase.PurchaseState.PENDING -> PurchaseOutcome.PENDING
            else -> PurchaseOutcome.UNAVAILABLE
        }
        purchase.products.forEach { productId -> pendingOutcomes.remove(productId)?.complete(outcome) }
        if (outcome == PurchaseOutcome.PURCHASED) {
            backgroundScope.launch { consumePurchase(purchase) }
        }
    }

    private fun completeAllPending(outcome: PurchaseOutcome) {
        pendingOutcomes.values.forEach { it.complete(outcome) }
        pendingOutcomes.clear()
    }

    private suspend fun ensureConnected(): Boolean {
        if (billingClient.isReady) return true
        return suspendCancellableCoroutine { continuation ->
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (continuation.isActive) {
                        continuation.resume(billingResult.responseCode == BillingResponseCode.OK)
                    }
                }

                override fun onBillingServiceDisconnected() {
                    // Automatic service reconnection is enabled; no action needed here.
                }
            })
        }
    }

    override suspend fun loadProducts(): List<SupportProduct> {
        if (!ensureConnected()) return emptyList()

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                SupportProductIds.ALL.map { id ->
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(id)
                        .setProductType(ProductType.INAPP)
                        .build()
                }
            )
            .build()

        val productDetailsList = suspendCancellableCoroutine<List<ProductDetails>> { continuation ->
            billingClient.queryProductDetailsAsync(params) { billingResult, result ->
                if (continuation.isActive) {
                    if (billingResult.responseCode == BillingResponseCode.OK) {
                        continuation.resume(result.productDetailsList)
                    } else {
                        continuation.resume(emptyList())
                    }
                }
            }
        }

        productDetailsById = productDetailsList.associateBy { it.productId }
        return productDetailsList.mapNotNull { details ->
            val offer = details.oneTimePurchaseOfferDetails ?: return@mapNotNull null
            SupportProduct(productId = details.productId, formattedPrice = offer.formattedPrice)
        }
    }

    override suspend fun purchase(activity: Activity, productId: String): PurchaseOutcome {
        if (!ensureConnected()) return PurchaseOutcome.UNAVAILABLE
        val productDetails = productDetailsById[productId] ?: return PurchaseOutcome.UNAVAILABLE
        val offerToken = productDetails.oneTimePurchaseOfferDetails?.offerToken
            ?: return PurchaseOutcome.UNAVAILABLE

        val deferred = CompletableDeferred<PurchaseOutcome>()
        pendingOutcomes[productId] = deferred

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(productDetails)
                        .setOfferToken(offerToken)
                        .build()
                )
            )
            .build()

        val launchResult = billingClient.launchBillingFlow(activity, flowParams)
        if (launchResult.responseCode != BillingResponseCode.OK) {
            pendingOutcomes.remove(productId)
            return if (launchResult.responseCode == BillingResponseCode.USER_CANCELED) {
                PurchaseOutcome.CANCELLED
            } else {
                PurchaseOutcome.UNAVAILABLE
            }
        }

        return withTimeoutOrNull(PURCHASE_FLOW_TIMEOUT_MS) { deferred.await() }
            ?: PurchaseOutcome.UNAVAILABLE.also { pendingOutcomes.remove(productId) }
    }

    override suspend fun consumeMissedPurchases() {
        if (!ensureConnected()) return

        val params = QueryPurchasesParams.newBuilder().setProductType(ProductType.INAPP).build()
        val purchases = suspendCancellableCoroutine<List<Purchase>> { continuation ->
            billingClient.queryPurchasesAsync(params) { billingResult, result ->
                if (continuation.isActive) {
                    if (billingResult.responseCode == BillingResponseCode.OK) {
                        continuation.resume(result)
                    } else {
                        continuation.resume(emptyList())
                    }
                }
            }
        }

        purchases
            .filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
            .forEach { consumePurchase(it) }
    }

    private suspend fun consumePurchase(purchase: Purchase) {
        val params = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        suspendCancellableCoroutine<Unit> { continuation ->
            billingClient.consumeAsync(params) { _, _ ->
                if (continuation.isActive) continuation.resume(Unit)
            }
        }
    }

    private companion object {
        const val PURCHASE_FLOW_TIMEOUT_MS = 5 * 60_000L
    }
}
