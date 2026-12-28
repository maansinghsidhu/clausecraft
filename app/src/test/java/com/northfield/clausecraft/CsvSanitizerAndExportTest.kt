package com.northfield.clausecraft

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.clausecraft.data.local.ClauseCraftDatabase
import com.northfield.clausecraft.data.local.ContractVaultRepository
import com.northfield.clausecraft.domain.ContractRuleEngine
import com.northfield.clausecraft.domain.CsvSanitizer
import com.northfield.clausecraft.domain.ExportFormatter
import com.northfield.clausecraft.domain.IndustryPreset
import com.northfield.clausecraft.domain.SampleContracts
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CsvSanitizerAndExportTest {
    @Test
    fun `csv sanitizer neutralizes formula injection payloads`() {
        assertEquals("\"'=CMD('calc')\"", CsvSanitizer.escapeCell("=CMD('calc')"))
        assertEquals("\"'+1+1\"", CsvSanitizer.escapeCell("+1+1"))
        assertEquals("\"'-2*3\"", CsvSanitizer.escapeCell("-2*3"))
        assertEquals("\"'@SUM(A1)\"", CsvSanitizer.escapeCell("@SUM(A1)"))
        assertEquals("\"'  =HYPERLINK\"", CsvSanitizer.escapeCell("  =HYPERLINK"))
        assertEquals("\"Safe \"\"Client\"\"\"", CsvSanitizer.escapeCell("Safe \"Client\""))
    }

    @Test
    fun `markdown and csv export include deal metadata`() {
        val scan = ContractRuleEngine.analyze(
            id = "e1",
            title = "=MaliciousDeal",
            clientName = "ClientCo",
            rawText = SampleContracts.designSow.text,
            preset = IndustryPreset.DESIGN_STUDIO,
        )
        val md = ExportFormatter.toMarkdownSummary(scan)
        val csv = ExportFormatter.toVaultCsv(listOf(scan))

        assertTrue(md.contains("ClauseCraft Risk & Redline Summary"))
        assertTrue(csv.contains("\"'=MaliciousDeal\""))
    }

    @Test
    fun `vault repository rejects oversized json import and saves cleanly`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, ClauseCraftDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = ContractVaultRepository(db.contractDao())
            val scan = ContractRuleEngine.analyze(
                id = "v1",
                title = "Saved Deal",
                clientName = "Beta Brand",
                rawText = SampleContracts.balancedStudioMsa.text,
                preset = IndustryPreset.DESIGN_STUDIO,
            )
            repo.save(scan)
            assertEquals(1, repo.getAllOnce().size)

            val oversized = "x".repeat(ContractVaultRepository.MAX_IMPORT_BYTES + 10)
            val importRes = repo.importVaultJson(oversized)
            assertTrue(importRes.isFailure)
        } finally {
            db.close()
        }
    }
}
