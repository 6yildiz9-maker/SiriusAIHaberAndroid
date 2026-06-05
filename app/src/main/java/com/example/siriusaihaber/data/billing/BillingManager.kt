package com.example.siriusaihaber.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BillingManager(
    context: Context,
    private val scope: CoroutineScope
) : PurchasesUpdatedListener {

    private val productIds = BillingConfig.supportProductIds

    private val _uiState = MutableStateFlow<BillingUiState>(
        if (productIds.isEmpty()) BillingUiState.Disabled else BillingUiState.Idle
    )
    val uiState: StateFlow<BillingUiState> = _uiState.asStateFlow()

    private val _supportPackages = MutableStateFlow(BillingConfig.placeholderPackages)
    val supportPackages: StateFlow<List<SupportPackage>> = _supportPackages.asStateFlow()

    private val billingClient: BillingClient? = if (productIds.isEmpty()) {
        null
    } else {
        BillingClient.newBuilder(context.applicationContext)
            .setListener(this)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build()
            )
            .enableAutoServiceReconnection()
            .build()
    }

    init {
        connect()
    }

    fun refreshProducts() {
        if (productIds.isEmpty()) {
            _uiState.value = BillingUiState.Disabled
            _supportPackages.value = BillingConfig.placeholderPackages
            return
        }
        connect()
    }

    private fun connect() {
        val client = billingClient ?: return
        if (client.isReady) {
            queryProducts()
            return
        }

        _uiState.value = BillingUiState.Loading
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingResponseCode.OK) {
                    queryProducts()
                } else {
                    _uiState.value = BillingUiState.Error(
                        "Google Play destek paketleri şu an hazırlanamadı: ${billingResult.debugMessage}"
                    )
                }
            }

            override fun onBillingServiceDisconnected() {
                _uiState.value = BillingUiState.Error("Google Play bağlantısı koptu, daha sonra tekrar deneyin.")
            }
        })
    }

    private fun queryProducts() {
        val client = billingClient ?: return
        val products = productIds.map { productId ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()

        client.queryProductDetailsAsync(params) { billingResult, productDetailsResult ->
            if (billingResult.responseCode == BillingResponseCode.OK) {
                val fetched = productDetailsResult.productDetailsList.map { it.toSupportPackage() }
                _supportPackages.value = if (fetched.isNotEmpty()) fetched else BillingConfig.placeholderPackages
                _uiState.value = BillingUiState.Ready
            } else {
                _uiState.value = BillingUiState.Error(
                    "Destek paketleri alınamadı: ${billingResult.debugMessage}"
                )
            }
        }
    }

    fun launchPurchase(activity: Activity, supportPackage: SupportPackage) {
        val client = billingClient
        val productDetails = supportPackage.productDetails
        if (client == null || productDetails == null) {
            _uiState.value = BillingUiState.Disabled
            return
        }

        _uiState.value = BillingUiState.Loading
        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(productDetails)
                        .build()
                )
            )
            .build()

        val result = client.launchBillingFlow(activity, params)
        if (result.responseCode != BillingResponseCode.OK) {
            _uiState.value = BillingUiState.Error("Satın alma başlatılamadı: ${result.debugMessage}")
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingResponseCode.OK -> purchases.orEmpty().forEach(::consumePurchase)
            BillingResponseCode.USER_CANCELED -> _uiState.value = BillingUiState.Idle
            else -> _uiState.value = BillingUiState.Error("Satın alma tamamlanamadı: ${billingResult.debugMessage}")
        }
    }

    private fun consumePurchase(purchase: Purchase) {
        val client = billingClient ?: return
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) return

        val params = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()

        client.consumeAsync(params) { billingResult, _ ->
            scope.launch(Dispatchers.Main) {
                _uiState.value = if (billingResult.responseCode == BillingResponseCode.OK) {
                    BillingUiState.Success("Desteğiniz için teşekkür ederiz. Sirius AI Haber sizinle güçleniyor.")
                } else {
                    BillingUiState.Error("Destek işlemi işlendi ama tüketim onayı alınamadı: ${billingResult.debugMessage}")
                }
            }
        }
    }

    fun destroy() {
        billingClient?.endConnection()
    }

    private fun ProductDetails.toSupportPackage(): SupportPackage {
        val offer = oneTimePurchaseOfferDetailsList?.firstOrNull()
        return SupportPackage(
            productId = productId,
            title = name.replace("(Sirius AI Haber)", "").trim(),
            description = description,
            formattedPrice = offer?.formattedPrice ?: "Satın Al",
            accentLabel = when {
                productId.contains("gold", ignoreCase = true) || productId.contains("altin", ignoreCase = true) -> "Premium"
                productId.contains("silver", ignoreCase = true) || productId.contains("gumus", ignoreCase = true) -> "Popüler"
                else -> "Destek"
            },
            productDetails = this
        )
    }
}
