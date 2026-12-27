package com.northfield.clausecraft

import com.northfield.clausecraft.domain.DealSimulationInput
import com.northfield.clausecraft.domain.IndustryPreset
import com.northfield.clausecraft.domain.ScopeCreepCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScopeCreepCalculatorTest {
    @Test
    fun `extra revisions and net-60 drag cut effective hourly yield`() {
        val baseline = ScopeCreepCalculator.simulate(
            DealSimulationInput(
                baseFeeUsd = 2000.0,
                estimatedHours = 20.0,
                includedRevisions = 2,
                projectedRevisions = 2,
                hoursPerExtraRevision = 4.0,
                netDays = 15,
                killFeePercent = 25,
                preset = IndustryPreset.DESIGN_STUDIO,
            ),
        )
        val bloated = ScopeCreepCalculator.simulate(
            DealSimulationInput(
                baseFeeUsd = 2000.0,
                estimatedHours = 20.0,
                includedRevisions = 2,
                projectedRevisions = 6,
                hoursPerExtraRevision = 4.0,
                netDays = 60,
                killFeePercent = 25,
                preset = IndustryPreset.DESIGN_STUDIO,
            ),
        )

        assertEquals(100.0, baseline.nominalHourlyRate, 0.01)
        assertEquals(100.0, baseline.effectiveHourlyRate, 0.01)
        assertEquals(500.0, baseline.killFeePayoutUsd, 0.01)
        assertTrue(bloated.effectiveHourlyRate < baseline.effectiveHourlyRate * 0.6)
        assertTrue(bloated.workingCapitalDragPercent > 0.0)
        assertEquals(9, bloated.yieldCurve.size)
    }

    @Test
    fun `zero and negative inputs clamp safely without division by zero`() {
        val res = ScopeCreepCalculator.simulate(
            DealSimulationInput(
                baseFeeUsd = -100.0,
                estimatedHours = 0.0,
                includedRevisions = -2,
                projectedRevisions = -1,
                netDays = -10,
                killFeePercent = 200,
            ),
        )
        assertEquals(0.0, res.effectiveHourlyRate, 0.001)
        assertEquals(0.0, res.killFeePayoutUsd, 0.001)
    }
}
