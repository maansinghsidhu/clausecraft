package com.northfield.clausecraft.data.billing

enum class EntitlementTier {
    FREE,
    PRO,
}

object BillingProductIds {
    const val PRO_MONTHLY = "clausecraft_pro_monthly"
    const val PRO_YEARLY = "clausecraft_pro_yearly"
    const val PRO_LIFETIME = "clausecraft_pro_lifetime"

    val subscriptionIds = listOf(PRO_YEARLY, PRO_MONTHLY)
    val inAppIds = listOf(PRO_LIFETIME)
}

data class BillingPlanOffer(
    val productId: String,
    val isSubscription: Boolean,
    val formattedPrice: String,
    val isBestValue: Boolean = false,
)

enum class BillingStatus {
    READY,
    UNAVAILABLE,
    PENDING_PURCHASE,
    ERROR,
}

data class BillingState(
    val tier: EntitlementTier = EntitlementTier.FREE,
    val hasLivePurchase: Boolean = false,
    val isDebugPreviewActive: Boolean = false,
    val status: BillingStatus = BillingStatus.READY,
    val statusMessage: String = "",
    val plans: List<BillingPlanOffer> = defaultPlans(),
) {
    companion object {
        fun defaultPlans(): List<BillingPlanOffer> = listOf(
            BillingPlanOffer(
                productId = BillingProductIds.PRO_YEARLY,
                isSubscription = true,
                formattedPrice = "$39.99 / yr",
                isBestValue = true,
            ),
            BillingPlanOffer(
                productId = BillingProductIds.PRO_MONTHLY,
                isSubscription = true,
                formattedPrice = "$6.99 / mo",
            ),
            BillingPlanOffer(
                productId = BillingProductIds.PRO_LIFETIME,
                isSubscription = false,
                formattedPrice = "$69.99",
            ),
        )
    }
}
