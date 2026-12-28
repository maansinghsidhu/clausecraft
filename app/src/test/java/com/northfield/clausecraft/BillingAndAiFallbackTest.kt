package com.northfield.clausecraft

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.northfield.clausecraft.data.ai.ContractAiAnalyzer
import com.northfield.clausecraft.data.billing.BillingRepository
import com.northfield.clausecraft.data.billing.BillingStatus
import com.northfield.clausecraft.data.billing.EntitlementTier
import com.northfield.clausecraft.domain.ContractRuleEngine
import com.northfield.clausecraft.domain.IndustryPreset
import com.northfield.clausecraft.domain.SampleContracts
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BillingAndAiFallbackTest {
    @Test
    fun `ai analyzer falls back cleanly offline with structured redlines`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val analyzer = ContractAiAnalyzer(context)
        val scan = ContractRuleEngine.analyze(
            id = "ai1",
            title = SampleContracts.ugcBrandTrap.title,
            clientName = SampleContracts.ugcBrandTrap.clientName,
            rawText = SampleContracts.ugcBrandTrap.text,
            preset = IndustryPreset.UGC_CREATOR,
        )

        val packet = analyzer.generateRedlinePacket(scan)
        assertTrue(packet.isOfflineFallback)
        assertTrue(packet.ipCarveOutClause.isNotBlank())
        assertTrue(packet.killFeeClause.isNotBlank())
        assertTrue(packet.revisionCapClause.isNotBlank())
        assertTrue(packet.netPaymentAddendum.isNotBlank())
        assertTrue(packet.redlines.isNotEmpty())
    }

    @Test
    fun `billing repository defaults free and leaves pro locked on empty or pending`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val billing = BillingRepository(context)
        assertEquals(EntitlementTier.FREE, billing.billingState.value.tier)

        billing.handlePurchases(emptyList(), null)
        assertEquals(EntitlementTier.FREE, billing.billingState.value.tier)
        assertEquals(BillingStatus.READY, billing.billingState.value.status)

        if (BuildConfig.DEBUG) {
            billing.setDebugProPreview(true)
            assertEquals(EntitlementTier.PRO, billing.billingState.value.tier)
            billing.setDebugProPreview(false)
            assertEquals(EntitlementTier.FREE, billing.billingState.value.tier)
        }
        billing.endConnection()
    }
}
