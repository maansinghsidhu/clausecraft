package com.northfield.clausecraft.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.clausecraft.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BillingRepository(
    context: Context,
) : PurchasesUpdatedListener {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val stateFlow = MutableStateFlow(BillingState())
    val billingState: StateFlow<BillingState> = stateFlow.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()

    @Volatile
    private var hasSubsEntitlement = false

    @Volatile
    private var hasInAppEntitlement = false

    @Volatile
    private var debugPreviewEnabled = false

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .enableAutoServiceReconnection()
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            refreshEntitlements()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            queryAllProducts()
                            refreshEntitlements()
                        } else {
                            stateFlow.update {
                                it.copy(
                                    status = BillingStatus.UNAVAILABLE,
                                    statusMessage = billingResult.debugMessage,
                                )
                            }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        // enableAutoServiceReconnection handles reconnects automatically
                    }
                },
            )
        }.onFailure { err ->
            stateFlow.update {
                it.copy(
                    status = BillingStatus.UNAVAILABLE,
                    statusMessage = err.message.orEmpty(),
                )
            }
        }
    }

    fun refreshEntitlements() {
        if (!billingClient.isReady) return
        queryPurchasesForType(BillingClient.ProductType.SUBS)
        queryPurchasesForType(BillingClient.ProductType.INAPP)
    }

    fun setDebugProPreview(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        debugPreviewEnabled = enabled
        recomputeEffectiveTier()
    }

    fun launchPurchaseFlow(activity: Activity, productId: String): Boolean {
        val details = productDetailsMap[productId] ?: return false
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken ?: return false
            productParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchases(purchases.orEmpty(), productType = null)
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                stateFlow.update { it.copy(status = BillingStatus.READY) }
            }
            else -> {
                stateFlow.update {
                    it.copy(
                        status = BillingStatus.ERROR,
                        statusMessage = billingResult.debugMessage,
                    )
                }
            }
        }
    }

    private fun queryAllProducts() {
        val subsList = BillingProductIds.subscriptionIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val inAppList = BillingProductIds.inAppIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        queryDetailsBatch(subsList)
        queryDetailsBatch(inAppList)
    }

    private fun queryDetailsBatch(products: List<QueryProductDetailsParams.Product>) {
        if (products.isEmpty()) return
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()
        billingClient.queryProductDetailsAsync(params) { billingResult, result ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                result.productDetailsList.forEach { details ->
                    productDetailsMap[details.productId] = details
                }
                updatePlansFromCatalog()
            }
        }
    }

    private fun updatePlansFromCatalog() {
        val updated = BillingState.defaultPlans().map { fallback ->
            val live = productDetailsMap[fallback.productId] ?: return@map fallback
            val price = if (live.productType == BillingClient.ProductType.SUBS) {
                live.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice
            } else {
                live.oneTimePurchaseOfferDetails?.formattedPrice
            }
            fallback.copy(formattedPrice = price ?: fallback.formattedPrice)
        }
        stateFlow.update {
            it.copy(
                plans = updated,
                status = if (it.status == BillingStatus.PENDING_PURCHASE) {
                    it.status
                } else {
                    BillingStatus.READY
                },
            )
        }
    }

    private fun queryPurchasesForType(productType: String) {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(productType)
            .build()
        billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                handlePurchases(purchases, productType)
            }
        }
    }

    internal fun handlePurchases(purchases: List<Purchase>, productType: String?) {
        var foundPurchased = false
        var foundPending = false
        val validIds = (BillingProductIds.subscriptionIds + BillingProductIds.inAppIds).toSet()

        purchases.forEach { purchase ->
            val matches = purchase.products.any { it in validIds }
            if (!matches) return@forEach
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    foundPurchased = true
                    if (!purchase.isAcknowledged) {
                        acknowledge(purchase)
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    foundPending = true
                }
                else -> Unit
            }
        }

        when (productType) {
            BillingClient.ProductType.SUBS -> hasSubsEntitlement = foundPurchased
            BillingClient.ProductType.INAPP -> hasInAppEntitlement = foundPurchased
            null -> {
                if (foundPurchased) {
                    refreshEntitlements()
                }
            }
        }

        if (foundPending && !foundPurchased) {
            stateFlow.update { it.copy(status = BillingStatus.PENDING_PURCHASE) }
        } else {
            stateFlow.update { it.copy(status = BillingStatus.READY) }
        }
        recomputeEffectiveTier()
    }

    private fun acknowledge(purchase: Purchase) {
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        scope.launch {
            billingClient.acknowledgePurchase(params) { _ -> }
        }
    }

    private fun recomputeEffectiveTier() {
        val live = hasSubsEntitlement || hasInAppEntitlement
        val effectivePro = live || (BuildConfig.DEBUG && debugPreviewEnabled)
        stateFlow.update {
            it.copy(
                tier = if (effectivePro) EntitlementTier.PRO else EntitlementTier.FREE,
                hasLivePurchase = live,
                isDebugPreviewActive = BuildConfig.DEBUG && debugPreviewEnabled,
            )
        }
    }

    fun endConnection() {
        runCatching { billingClient.endConnection() }
    }
}
