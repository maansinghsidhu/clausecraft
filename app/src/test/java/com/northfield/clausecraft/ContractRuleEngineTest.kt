package com.northfield.clausecraft

import com.northfield.clausecraft.domain.ClausePillar
import com.northfield.clausecraft.domain.ContractRuleEngine
import com.northfield.clausecraft.domain.IndustryPreset
import com.northfield.clausecraft.domain.RiskSeverity
import com.northfield.clausecraft.domain.SampleContracts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContractRuleEngineTest {
    @Test
    fun `ugc brand trap scores low and flags core creator traps`() {
        val result = ContractRuleEngine.analyze(
            id = "t1",
            title = SampleContracts.ugcBrandTrap.title,
            clientName = SampleContracts.ugcBrandTrap.clientName,
            rawText = SampleContracts.ugcBrandTrap.text,
            preset = IndustryPreset.UGC_CREATOR,
        )

        assertTrue("Expected low score for UGC trap, got ${result.dealSafetyScore}", result.dealSafetyScore < 40)
        assertEquals(8, result.findings.size)
        assertEquals(60, result.paymentDueDays)
        assertFalse(result.hasKillFee)

        val byPillar = result.findings.associateBy { it.pillar }
        assertEquals(RiskSeverity.TRAP, byPillar[ClausePillar.WORK_FOR_HIRE_IP]?.severity)
        assertEquals(RiskSeverity.TRAP, byPillar[ClausePillar.PERPETUAL_LICENSE]?.severity)
        assertEquals(RiskSeverity.TRAP, byPillar[ClausePillar.KILL_FEE]?.severity)
        assertEquals(RiskSeverity.TRAP, byPillar[ClausePillar.UNLIMITED_REVISIONS]?.severity)
    }

    @Test
    fun `balanced studio msa scores high and preserves creator rights`() {
        val result = ContractRuleEngine.analyze(
            id = "t2",
            title = SampleContracts.balancedStudioMsa.title,
            clientName = SampleContracts.balancedStudioMsa.clientName,
            rawText = SampleContracts.balancedStudioMsa.text,
            preset = IndustryPreset.DESIGN_STUDIO,
        )

        assertTrue("Expected high score for balanced MSA, got ${result.dealSafetyScore}", result.dealSafetyScore >= 85)
        assertEquals(15, result.paymentDueDays)
        assertEquals(25, result.killFeePercent)
        assertTrue(result.hasKillFee)
    }

    @Test
    fun `engine extracts net-90 and custom kill fee and bounds huge inputs`() {
        val hugePrefix = "A".repeat(ContractRuleEngine.MAX_CONTRACT_CHARS + 500)
        val text = "Fee is $5,000 payable Net 90 days with a 35% kill fee upon cancellation. $hugePrefix"
        val result = ContractRuleEngine.analyze(
            id = "t3",
            title = "Custom Deal",
            clientName = "Acme",
            rawText = text,
            preset = IndustryPreset.CONSULTING,
        )

        assertEquals(ContractRuleEngine.MAX_CONTRACT_CHARS, result.rawText.length)
        assertEquals(90, result.paymentDueDays)
        assertEquals(35, result.killFeePercent)
        assertEquals(5000.0, result.simulationInput.baseFeeUsd, 0.1)
    }
}
