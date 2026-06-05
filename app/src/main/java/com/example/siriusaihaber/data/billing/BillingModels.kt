package com.example.siriusaihaber.data.billing

import com.android.billingclient.api.ProductDetails

data class SupportPackage(
    val productId: String,
    val title: String,
    val description: String,
    val formattedPrice: String,
    val accentLabel: String,
    val productDetails: ProductDetails? = null
) {
    val isPurchasable: Boolean = productDetails != null
}

sealed interface BillingUiState {
    data object Idle : BillingUiState
    data object Loading : BillingUiState
    data object Disabled : BillingUiState
    data object Ready : BillingUiState
    data class Success(val message: String) : BillingUiState
    data class Error(val message: String) : BillingUiState
}
