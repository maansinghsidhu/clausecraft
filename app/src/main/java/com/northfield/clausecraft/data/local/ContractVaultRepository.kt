package com.northfield.clausecraft.data.local

import com.northfield.clausecraft.domain.ClauseFinding
import com.northfield.clausecraft.domain.ClausePillar
import com.northfield.clausecraft.domain.ContractRuleEngine
import com.northfield.clausecraft.domain.ContractScanResult
import com.northfield.clausecraft.domain.DealSimulationInput
import com.northfield.clausecraft.domain.IndustryPreset
import com.northfield.clausecraft.domain.RiskSeverity
import com.northfield.clausecraft.domain.ScopeCreepCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class VaultExportPayload(
    val schemaVersion: Int = 1,
    val contracts: List<ContractScanResult>,
)

class ContractVaultRepository(
    private val dao: ContractDao,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    fun observeContracts(): Flow<List<ContractScanResult>> {
        return dao.observeAllContracts().map { list -> list.map(::toDomain) }
    }

    suspend fun getAllOnce(): List<ContractScanResult> {
        return dao.getAllContractsOnce().map(::toDomain)
    }

    suspend fun save(scan: ContractScanResult) {
        val contractEntity = ContractEntity(
            id = scan.id,
            title = scan.title,
            clientName = scan.clientName,
            presetName = scan.preset.name,
            rawText = scan.rawText.take(ContractRuleEngine.MAX_CONTRACT_CHARS),
            dealSafetyScore = scan.dealSafetyScore,
            baseFeeUsd = scan.simulationInput.baseFeeUsd,
            estimatedHours = scan.simulationInput.estimatedHours,
            includedRevisions = scan.simulationInput.includedRevisions,
            projectedRevisions = scan.simulationInput.projectedRevisions,
            hoursPerExtraRevision = scan.simulationInput.hoursPerExtraRevision,
            paymentDueDays = scan.paymentDueDays,
            killFeePercent = scan.killFeePercent,
            effectiveHourlyRate = scan.simulation.effectiveHourlyRate,
            createdAtEpochMs = scan.createdAtEpochMs,
        )
        val findingEntities = scan.findings.map { f ->
            ClauseFindingEntity(
                id = "${scan.id}_${f.clauseCode}",
                contractId = scan.id,
                pillarName = f.pillar.name,
                clauseCode = f.clauseCode,
                severityName = f.severity.name,
                scorePenalty = f.scorePenalty,
                matchedExcerpt = f.matchedExcerpt,
                summary = f.summary,
                financialImpact = f.financialImpact,
                counterClause = f.counterClause,
                detected = f.detected,
            )
        }
        dao.saveContractWithFindings(contractEntity, findingEntities)
    }

    suspend fun delete(id: String) {
        dao.deleteById(id)
    }

    fun encodeVaultJson(scans: List<ContractScanResult>): String {
        return json.encodeToString(VaultExportPayload(contracts = scans.take(MAX_IMPORT_CONTRACTS)))
    }

    suspend fun importVaultJson(rawJson: String): Result<Int> {
        if (rawJson.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Import file exceeds 2 MB safety limit"))
        }
        return runCatching {
            val payload = json.decodeFromString<VaultExportPayload>(rawJson)
            val bounded = payload.contracts.take(MAX_IMPORT_CONTRACTS)
            bounded.forEach { save(it) }
            bounded.size
        }
    }

    private fun toDomain(row: ContractWithFindings): ContractScanResult {
        val c = row.contract
        val preset = runCatching { IndustryPreset.valueOf(c.presetName) }
            .getOrDefault(IndustryPreset.UGC_CREATOR)
        val simInput = DealSimulationInput(
            baseFeeUsd = c.baseFeeUsd,
            estimatedHours = c.estimatedHours,
            includedRevisions = c.includedRevisions,
            projectedRevisions = c.projectedRevisions,
            hoursPerExtraRevision = c.hoursPerExtraRevision,
            netDays = c.paymentDueDays,
            killFeePercent = c.killFeePercent,
            preset = preset,
        )
        val findings = row.findings.sortedBy { it.clauseCode }.map { f ->
            ClauseFinding(
                pillar = runCatching { ClausePillar.valueOf(f.pillarName) }
                    .getOrDefault(ClausePillar.WORK_FOR_HIRE_IP),
                clauseCode = f.clauseCode,
                severity = runCatching { RiskSeverity.valueOf(f.severityName) }
                    .getOrDefault(RiskSeverity.CAUTION),
                scorePenalty = f.scorePenalty,
                matchedExcerpt = f.matchedExcerpt,
                summary = f.summary,
                financialImpact = f.financialImpact,
                counterClause = f.counterClause,
                detected = f.detected,
            )
        }
        return ContractScanResult(
            id = c.id,
            title = c.title,
            clientName = c.clientName,
            preset = preset,
            rawText = c.rawText,
            dealSafetyScore = c.dealSafetyScore,
            findings = findings,
            simulation = ScopeCreepCalculator.simulate(simInput),
            simulationInput = simInput,
            paymentDueDays = c.paymentDueDays,
            killFeePercent = c.killFeePercent,
            hasKillFee = c.killFeePercent > 0,
            createdAtEpochMs = c.createdAtEpochMs,
        )
    }

    companion object {
        const val MAX_IMPORT_BYTES = 2 * 1024 * 1024
        const val MAX_IMPORT_CONTRACTS = 200
    }
}
