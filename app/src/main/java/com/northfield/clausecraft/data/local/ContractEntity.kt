package com.northfield.clausecraft.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "contracts")
data class ContractEntity(
    @PrimaryKey val id: String,
    val title: String,
    val clientName: String,
    val presetName: String,
    val rawText: String,
    val dealSafetyScore: Int,
    val baseFeeUsd: Double,
    val estimatedHours: Double,
    val includedRevisions: Int,
    val projectedRevisions: Int,
    val hoursPerExtraRevision: Double,
    val paymentDueDays: Int,
    val killFeePercent: Int,
    val effectiveHourlyRate: Double,
    val createdAtEpochMs: Long,
)

@Entity(
    tableName = "clause_findings",
    foreignKeys = [
        ForeignKey(
            entity = ContractEntity::class,
            parentColumns = ["id"],
            childColumns = ["contractId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("contractId")],
)
data class ClauseFindingEntity(
    @PrimaryKey val id: String,
    val contractId: String,
    val pillarName: String,
    val clauseCode: String,
    val severityName: String,
    val scorePenalty: Int,
    val matchedExcerpt: String,
    val summary: String,
    val financialImpact: String,
    val counterClause: String,
    val detected: Boolean,
)
