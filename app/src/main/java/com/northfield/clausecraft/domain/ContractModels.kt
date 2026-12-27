package com.northfield.clausecraft.domain

import kotlinx.serialization.Serializable

@Serializable
enum class IndustryPreset(
    val displayKey: String,
    val targetHourlyRateUsd: Double,
    val maxAcceptableNetDays: Int,
    val expectedKillFeePercent: Int,
    val defaultHoursPerExtraRevision: Double,
) {
    UGC_CREATOR(
        displayKey = "ugc",
        targetHourlyRateUsd = 95.0,
        maxAcceptableNetDays = 30,
        expectedKillFeePercent = 25,
        defaultHoursPerExtraRevision = 3.5,
    ),
    DESIGN_STUDIO(
        displayKey = "design",
        targetHourlyRateUsd = 125.0,
        maxAcceptableNetDays = 30,
        expectedKillFeePercent = 25,
        defaultHoursPerExtraRevision = 4.5,
    ),
    SOFTWARE_CONTRACTOR(
        displayKey = "software",
        targetHourlyRateUsd = 150.0,
        maxAcceptableNetDays = 30,
        expectedKillFeePercent = 20,
        defaultHoursPerExtraRevision = 6.0,
    ),
    CONSULTING(
        displayKey = "consulting",
        targetHourlyRateUsd = 165.0,
        maxAcceptableNetDays = 15,
        expectedKillFeePercent = 30,
        defaultHoursPerExtraRevision = 3.0,
    ),
}

@Serializable
enum class ClausePillar(val clauseCode: String) {
    WORK_FOR_HIRE_IP("CL-01"),
    PERPETUAL_LICENSE("CL-02"),
    KILL_FEE("CL-03"),
    NET_PAYMENT_TERMS("CL-04"),
    NON_COMPETE_EXCLUSIVITY("CL-05"),
    UNLIMITED_REVISIONS("CL-06"),
    INDEMNITY_CAP("CL-07"),
    PORTFOLIO_RIGHTS("CL-08"),
}

@Serializable
enum class RiskSeverity {
    SAFE,
    CAUTION,
    TRAP,
}

@Serializable
data class ClauseFinding(
    val pillar: ClausePillar,
    val clauseCode: String,
    val severity: RiskSeverity,
    val scorePenalty: Int,
    val matchedExcerpt: String,
    val summary: String,
    val financialImpact: String,
    val counterClause: String,
    val detected: Boolean,
)

@Serializable
data class DealSimulationInput(
    val baseFeeUsd: Double = 2400.0,
    val estimatedHours: Double = 16.0,
    val includedRevisions: Int = 2,
    val projectedRevisions: Int = 4,
    val hoursPerExtraRevision: Double = 3.5,
    val netDays: Int = 45,
    val killFeePercent: Int = 0,
    val preset: IndustryPreset = IndustryPreset.UGC_CREATOR,
)

@Serializable
data class YieldPoint(
    val revisions: Int,
    val effectiveHourlyRate: Double,
    val netDaysAdjustedRate: Double,
)

@Serializable
data class DealSimulationResult(
    val nominalHourlyRate: Double,
    val effectiveHourlyRate: Double,
    val worstCaseHourlyRate: Double,
    val killFeePayoutUsd: Double,
    val workingCapitalDragPercent: Double,
    val yieldCurve: List<YieldPoint>,
    val breakEvenRate: Double,
)

@Serializable
data class ContractScanResult(
    val id: String,
    val title: String,
    val clientName: String,
    val preset: IndustryPreset,
    val rawText: String,
    val dealSafetyScore: Int,
    val findings: List<ClauseFinding>,
    val simulation: DealSimulationResult,
    val simulationInput: DealSimulationInput,
    val paymentDueDays: Int,
    val killFeePercent: Int,
    val hasKillFee: Boolean,
    val createdAtEpochMs: Long,
)
