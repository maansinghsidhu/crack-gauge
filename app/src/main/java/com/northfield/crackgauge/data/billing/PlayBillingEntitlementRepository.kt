package com.northfield.crackgauge.data.billing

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
import com.northfield.crackgauge.data.preferences.AppPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PlayBillingEntitlementRepository(
    context: Context,
    private val preferencesRepository: AppPreferencesRepository,
) : EntitlementRepository, PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mutableState = MutableStateFlow(EntitlementState())
    override val state: StateFlow<EntitlementState> = mutableState.asStateFlow()

    private val productDetailsCache = mutableMapOf<String, ProductDetails>()
    private var liveOwnedProductId: String? = null
    private var isDebugPreviewActive: Boolean = false

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    override fun start() {
        scope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                isDebugPreviewActive = prefs.debugProPreview
                recomputeTier()
            }
        }
        connectIfNeeded()
    }

    override fun reconcileOnResume() {
        if (billingClient.isReady) {
            queryActivePurchases(isRestore = false)
        } else {
            connectIfNeeded()
        }
    }

    override fun refreshCatalog() {
        if (!billingClient.isReady) {
            connectIfNeeded()
            return
        }
        queryCatalogDetails()
    }

    override fun restorePurchases() {
        mutableState.update {
            it.copy(isRestoring = true, statusMessage = "Checking Google Play entitlements...")
        }
        if (billingClient.isReady) {
            queryActivePurchases(isRestore = true)
        } else {
            connectIfNeeded()
        }
    }

    override fun launchPurchase(activity: Activity, productId: String) {
        if (!billingClient.isReady) {
            mutableState.update {
                it.copy(
                    statusMessage = "Google Play Billing unavailable offline. " +
                        "Use Pro Preview below for offline testing.",
                )
            }
            connectIfNeeded()
        } else {
            val details = productDetailsCache[productId]
            if (details == null) {
                mutableState.update {
                    it.copy(statusMessage = "Plan details not loaded from Play Store yet; refreshing catalog...")
                }
                queryCatalogDetails()
            } else {
                launchReadyBillingFlow(activity, details)
            }
        }
    }

    private fun launchReadyBillingFlow(activity: Activity, details: ProductDetails) {
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                mutableState.update {
                    it.copy(statusMessage = "No active subscription offer found for ${details.productId}.")
                }
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            mutableState.update {
                it.copy(statusMessage = "Billing prompt cancelled or unavailable (${result.debugMessage}).")
            }
        }
    }

    override suspend fun setDebugProPreview(enabled: Boolean) {
        preferencesRepository.setDebugProPreview(enabled)
        isDebugPreviewActive = enabled
        recomputeTier()
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> processPurchaseList(purchases.orEmpty(), isRestore = false)
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                mutableState.update { it.copy(statusMessage = "Purchase cancelled.") }
            }
            else -> {
                mutableState.update {
                    it.copy(statusMessage = "Play Billing notice: ${billingResult.debugMessage}")
                }
            }
        }
    }

    private fun connectIfNeeded() {
        if (billingClient.isReady ||
            mutableState.value.connectionStatus == BillingConnectionStatus.CONNECTING
        ) {
            return
        }
        mutableState.update { it.copy(connectionStatus = BillingConnectionStatus.CONNECTING) }
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        mutableState.update {
                            it.copy(connectionStatus = BillingConnectionStatus.READY)
                        }
                        queryCatalogDetails()
                        queryActivePurchases(isRestore = false)
                    } else {
                        mutableState.update {
                            it.copy(
                                connectionStatus = BillingConnectionStatus.UNAVAILABLE,
                                isRestoring = false,
                                statusMessage = "Play Store Billing unavailable on this device.",
                            )
                        }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    mutableState.update {
                        it.copy(
                            connectionStatus = BillingConnectionStatus.DISCONNECTED,
                            isRestoring = false,
                        )
                    }
                }
            },
        )
    }

    private fun queryCatalogDetails() {
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(EntitlementState.SKU_MONTHLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(EntitlementState.SKU_YEARLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                ),
            )
            .build()

        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(EntitlementState.SKU_LIFETIME)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build(),
                ),
            )
            .build()

        billingClient.queryProductDetailsAsync(subsParams) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                detailsResult.productDetailsList.forEach { productDetailsCache[it.productId] = it }
                publishCatalogPlans()
            }
        }

        billingClient.queryProductDetailsAsync(inAppParams) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                detailsResult.productDetailsList.forEach { productDetailsCache[it.productId] = it }
                publishCatalogPlans()
            }
        }
    }

    private fun publishCatalogPlans() {
        val defaults = EntitlementState.defaultFallbackPlans()
        val updated = defaults.map { plan ->
            val details = productDetailsCache[plan.productId] ?: return@map plan
            val price = if (plan.isSubscription) {
                details.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice
            } else {
                details.oneTimePurchaseOfferDetails?.formattedPrice
            }
            if (!price.isNullOrBlank()) plan.copy(formattedPrice = price) else plan
        }
        mutableState.update { it.copy(plans = updated) }
    }

    private fun queryActivePurchases(isRestore: Boolean) {
        val collected = mutableListOf<Purchase>()
        var pendingCalls = 2

        fun onTypeComplete() {
            pendingCalls -= 1
            if (pendingCalls <= 0) {
                processPurchaseList(collected, isRestore)
            }
        }

        val subsQuery = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inAppQuery = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(subsQuery) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                collected.addAll(purchases)
            }
            onTypeComplete()
        }

        billingClient.queryPurchasesAsync(inAppQuery) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                collected.addAll(purchases)
            }
            onTypeComplete()
        }
    }

    private fun processPurchaseList(
        purchases: List<Purchase>,
        isRestore: Boolean,
    ) {
        var foundPending = false
        var matchedSku: String? = null
        val knownSkus = setOf(
            EntitlementState.SKU_MONTHLY,
            EntitlementState.SKU_YEARLY,
            EntitlementState.SKU_LIFETIME,
        )

        purchases.forEach { purchase ->
            val sku = purchase.products.firstOrNull { it in knownSkus } ?: return@forEach
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    matchedSku = sku
                    if (!purchase.isAcknowledged) {
                        val ack = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ack) { }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    foundPending = true
                }
            }
        }

        liveOwnedProductId = matchedSku
        recomputeTier(foundPending = foundPending, isRestore = isRestore)
    }

    private fun recomputeTier(
        foundPending: Boolean = mutableState.value.hasPendingPurchase,
        isRestore: Boolean = false,
    ) {
        val tier = if (liveOwnedProductId != null || isDebugPreviewActive) {
            AppTier.PRO
        } else {
            AppTier.FREE
        }
        val activeId = liveOwnedProductId ?: if (isDebugPreviewActive) "debug_pro_preview" else null
        val message = when {
            foundPending -> "Purchase pending payment confirmation; Pro unlocks once settled."
            liveOwnedProductId != null -> "CrackGauge Pro active ($liveOwnedProductId)."
            isDebugPreviewActive -> "Offline Pro Preview active for testing."
            isRestore -> "No active Play purchases found for this Google account."
            else -> "Free Tier active — offline triage & CSV export unlocked."
        }
        mutableState.update {
            it.copy(
                tier = tier,
                activeProductId = activeId,
                isDebugPreview = isDebugPreviewActive,
                isRestoring = false,
                hasPendingPurchase = foundPending,
                statusMessage = message,
            )
        }
    }
}
