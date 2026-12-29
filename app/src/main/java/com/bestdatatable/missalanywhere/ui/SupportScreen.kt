package com.bestdatatable.missalanywhere.ui

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bestdatatable.missalanywhere.R
import com.bestdatatable.missalanywhere.data.billing.SupportProduct
import com.bestdatatable.missalanywhere.data.billing.SupportProductIds

@Composable
fun SupportScreen(
    viewModel: SupportViewModel,
    activity: Activity,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.loadProductsIfNeeded() }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Text(
            text = stringResource(R.string.support_description),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(28.dp))

        when (val state = uiState) {
            SupportUiState.Loading -> {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            SupportUiState.Unavailable -> {
                Text(
                    text = stringResource(R.string.support_unavailable),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            is SupportUiState.Available -> {
                state.products.forEach { product ->
                    Button(
                        onClick = { viewModel.purchase(activity, product.productId) },
                        enabled = !state.isPurchasing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Text(supportOptionLabel(product))
                    }
                }
                state.notice?.let { notice ->
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = when (notice) {
                            SupportNotice.THANK_YOU -> stringResource(R.string.support_thank_you)
                            SupportNotice.PENDING -> stringResource(R.string.support_pending)
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun supportOptionLabel(product: SupportProduct): String {
    val tierRes = when (product.productId) {
        SupportProductIds.SMALL -> R.string.support_option_small
        SupportProductIds.MEDIUM -> R.string.support_option_medium
        SupportProductIds.LARGE -> R.string.support_option_large
        else -> null
    }
    val tier = tierRes?.let { stringResource(it) }
    return if (tier != null) "$tier — ${product.formattedPrice}" else product.formattedPrice
}
