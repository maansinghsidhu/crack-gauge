package com.northfield.crackgauge.data.billing

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow

enum class AppTier {
    FREE,
    PRO,
}

enum class BillingConnectionStatus {
    DISCONNECTED,
    CONNECTING,
    READY,
    UNAVAILABLE,
}

data class BillingPlanUi(
    val productId: String,
    val title: String,
    val subtitle: String,
    val formattedPrice: String,
    val isBestValue: Boolean = false,
    val isSubscription: Boolean = true,
)

data class EntitlementState(
    val tier: AppTier = AppTier.FREE,
    val activeProductId: String? = null,
    val isDebugPreview: Boolean = false,
    val connectionStatus: BillingConnectionStatus = BillingConnectionStatus.DISCONNECTED,
    val plans: List<BillingPlanUi> = defaultFallbackPlans(),
    val statusMessage: String = "Free Tier active — offline triage & CSV export unlocked.",
    val isRestoring: Boolean = false,
    val hasPendingPurchase: Boolean = false,
) {
    val isPro: Boolean
        get() = tier == AppTier.PRO

    companion object {
        const val SKU_MONTHLY = "crackgauge_pro_monthly"
        const val SKU_YEARLY = "crackgauge_pro_yearly"
        const val SKU_LIFETIME = "crackgauge_pro_lifetime"

        fun defaultFallbackPlans(): List<BillingPlanUi> = listOf(
            BillingPlanUi(
                productId = SKU_YEARLY,
                title = "Pro Annual",
                subtitle = "Gemini AI photo triage, PDF plates & cloud sync",
                formattedPrice = "$29.99 / yr",
                isBestValue = true,
                isSubscription = true,
            ),
            BillingPlanUi(
                productId = SKU_MONTHLY,
                title = "Pro Monthly",
                subtitle = "Flexible month-to-month inspection pass",
                formattedPrice = "$4.99 / mo",
                isBestValue = false,
                isSubscription = true,
            ),
            BillingPlanUi(
                productId = SKU_LIFETIME,
                title = "Pro Lifetime",
                subtitle = "One-time purchase, zero recurring fees",
                formattedPrice = "$59.99",
                isBestValue = false,
                isSubscription = false,
            ),
        )
    }
}

interface EntitlementRepository {
    val state: StateFlow<EntitlementState>

    fun start()
    fun reconcileOnResume()
    fun refreshCatalog()
    fun restorePurchases()
    fun launchPurchase(activity: Activity, productId: String)
    suspend fun setDebugProPreview(enabled: Boolean)
}
