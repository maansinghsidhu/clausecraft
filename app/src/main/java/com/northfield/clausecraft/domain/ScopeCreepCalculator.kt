package com.northfield.clausecraft.domain

import kotlin.math.max

object ScopeCreepCalculator {
    const val MAX_CURVE_REVISIONS = 8

    fun simulate(input: DealSimulationInput): DealSimulationResult {
        val safeFee = input.baseFeeUsd.coerceAtLeast(0.0)
        val safeHours = input.estimatedHours.coerceAtLeast(1.0)
        val safeIncluded = input.includedRevisions.coerceIn(0, 10)
        val safeProjected = input.projectedRevisions.coerceIn(0, 20)
        val safeHoursPerRev = input.hoursPerExtraRevision.coerceIn(0.5, 24.0)
        val safeNetDays = input.netDays.coerceIn(0, 180)
        val safeKillFeePct = input.killFeePercent.coerceIn(0, 100)

        val nominalRate = safeFee / safeHours
        val cashDragRatio = cashWaitDragRatio(safeNetDays)
        val workingCapitalDragPercent = cashDragRatio * 100.0

        val curve = (0..MAX_CURVE_REVISIONS).map { rev ->
            val extraRevs = max(0, rev - safeIncluded)
            val totalHours = safeHours + extraRevs * safeHoursPerRev
            val rawEffective = safeFee / totalHours
            val netAdjusted = rawEffective * (1.0 - cashDragRatio)
            YieldPoint(
                revisions = rev,
                effectiveHourlyRate = rawEffective,
                netDaysAdjustedRate = netAdjusted,
            )
        }

        val activeExtra = max(0, safeProjected - safeIncluded)
        val activeHours = safeHours + activeExtra * safeHoursPerRev
        val activeRawRate = safeFee / activeHours
        val activeNetAdjusted = activeRawRate * (1.0 - cashDragRatio)

        val worstCaseHours = safeHours + max(0, MAX_CURVE_REVISIONS - safeIncluded) * safeHoursPerRev
        val worstCaseNetAdjusted = (safeFee / worstCaseHours) * (1.0 - cashDragRatio)

        val killFeePayout = safeFee * (safeKillFeePct / 100.0)
        val breakEvenRate = input.preset.targetHourlyRateUsd

        return DealSimulationResult(
            nominalHourlyRate = nominalRate,
            effectiveHourlyRate = activeNetAdjusted,
            worstCaseHourlyRate = worstCaseNetAdjusted,
            killFeePayoutUsd = killFeePayout,
            workingCapitalDragPercent = workingCapitalDragPercent,
            yieldCurve = curve,
            breakEvenRate = breakEvenRate,
        )
    }

    private fun cashWaitDragRatio(netDays: Int): Double {
        if (netDays <= 15) return 0.0
        val excessDays = (netDays - 15).coerceAtMost(165)
        // Combines working-capital cost + late-invoice collection risk drag
        return ((excessDays / 365.0) * 0.35 + (excessDays / 180.0) * 0.06).coerceIn(0.0, 0.25)
    }
}
