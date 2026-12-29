package com.bestdatatable.missalanywhere.ui

import android.app.Activity
import com.bestdatatable.missalanywhere.data.billing.PurchaseOutcome
import com.bestdatatable.missalanywhere.data.billing.SupportBillingClient
import com.bestdatatable.missalanywhere.data.billing.SupportProduct
import com.bestdatatable.missalanywhere.data.billing.SupportProductIds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private val SAMPLE_PRODUCTS = listOf(
    SupportProduct(SupportProductIds.SMALL, "$0.99"),
    SupportProduct(SupportProductIds.MEDIUM, "$2.99"),
    SupportProduct(SupportProductIds.LARGE, "$4.99")
)

private class FakeSupportBillingClient(
    private val products: List<SupportProduct> = SAMPLE_PRODUCTS,
    private val outcome: PurchaseOutcome = PurchaseOutcome.PURCHASED
) : SupportBillingClient {
    var purchaseCallCount = 0
        private set
    var consumeMissedCallCount = 0
        private set
    var loadProductsCallCount = 0
        private set

    override suspend fun loadProducts(): List<SupportProduct> {
        loadProductsCallCount++
        return products
    }

    override suspend fun purchase(activity: Activity, productId: String): PurchaseOutcome {
        purchaseCallCount++
        return outcome
    }

    override suspend fun consumeMissedPurchases() {
        consumeMissedCallCount++
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SupportViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `a successful purchase shows a thank-you notice`() = runTest {
        val viewModel = SupportViewModel(FakeSupportBillingClient(outcome = PurchaseOutcome.PURCHASED))
        viewModel.loadProductsIfNeeded()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.purchase(Activity(), SupportProductIds.SMALL)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value as SupportUiState.Available
        assertEquals(SupportNotice.THANK_YOU, state.notice)
        assertFalse(state.isPurchasing)
    }

    @Test
    fun `a pending purchase shows a pending notice`() = runTest {
        val viewModel = SupportViewModel(FakeSupportBillingClient(outcome = PurchaseOutcome.PENDING))
        viewModel.loadProductsIfNeeded()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.purchase(Activity(), SupportProductIds.MEDIUM)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value as SupportUiState.Available
        assertEquals(SupportNotice.PENDING, state.notice)
        assertFalse(state.isPurchasing)
    }

    @Test
    fun `a cancelled purchase shows no notice and returns to the normal screen`() = runTest {
        val viewModel = SupportViewModel(FakeSupportBillingClient(outcome = PurchaseOutcome.CANCELLED))
        viewModel.loadProductsIfNeeded()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.purchase(Activity(), SupportProductIds.LARGE)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value as SupportUiState.Available
        assertEquals(null, state.notice)
        assertFalse(state.isPurchasing)
    }

    @Test
    fun `no products available shows the unavailable state`() = runTest {
        val viewModel = SupportViewModel(FakeSupportBillingClient(products = emptyList()))
        viewModel.loadProductsIfNeeded()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(SupportUiState.Unavailable, viewModel.uiState.value)
    }

    @Test
    fun `a missed purchase is consumed when the app resumes`() = runTest {
        val billing = FakeSupportBillingClient()
        val viewModel = SupportViewModel(billing)

        viewModel.onResume()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, billing.consumeMissedCallCount)
    }

    @Test
    fun `loadProductsIfNeeded only fetches once across repeated calls`() = runTest {
        val billing = FakeSupportBillingClient()
        val viewModel = SupportViewModel(billing)

        viewModel.loadProductsIfNeeded()
        viewModel.loadProductsIfNeeded()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value is SupportUiState.Available)
        assertEquals(1, billing.loadProductsCallCount)
    }
}
