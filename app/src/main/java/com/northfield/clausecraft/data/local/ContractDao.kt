package com.northfield.clausecraft.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

data class ContractWithFindings(
    @Embedded val contract: ContractEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "contractId",
    )
    val findings: List<ClauseFindingEntity>,
)

@Dao
interface ContractDao {
    @Transaction
    @Query("SELECT * FROM contracts ORDER BY createdAtEpochMs DESC")
    fun observeAllContracts(): Flow<List<ContractWithFindings>>

    @Transaction
    @Query("SELECT * FROM contracts ORDER BY createdAtEpochMs DESC")
    suspend fun getAllContractsOnce(): List<ContractWithFindings>

    @Transaction
    @Query("SELECT * FROM contracts WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ContractWithFindings?

    @Upsert
    suspend fun upsertContract(contract: ContractEntity)

    @Upsert
    suspend fun upsertFindings(findings: List<ClauseFindingEntity>)

    @Transaction
    suspend fun saveContractWithFindings(
        contract: ContractEntity,
        findings: List<ClauseFindingEntity>,
    ) {
        upsertContract(contract)
        upsertFindings(findings)
    }

    @Query("DELETE FROM contracts WHERE id = :id")
    suspend fun deleteById(id: String)
}
