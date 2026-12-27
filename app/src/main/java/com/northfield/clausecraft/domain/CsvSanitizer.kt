package com.northfield.clausecraft.domain

object CsvSanitizer {
    private val formulaPrefixes = setOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCell(raw: String?): String {
        if (raw.isNullOrEmpty()) return "\"\""
        val trimmedStart = raw.trimStart(' ')
        val needsFormulaPrefix = trimmedStart.firstOrNull()?.let { it in formulaPrefixes } == true
        val neutralized = if (needsFormulaPrefix) "'$raw" else raw
        val doubledQuotes = neutralized.replace("\"", "\"\"")
        return "\"$doubledQuotes\""
    }
}

object ExportFormatter {
    fun toMarkdownSummary(scan: ContractScanResult): String {
        val sb = StringBuilder()
        sb.appendLine("# ClauseCraft Risk & Redline Summary: ${scan.title}")
        sb.appendLine("- **Client:** ${scan.clientName}")
        sb.appendLine("- **Discipline:** ${scan.preset.name}")
        sb.appendLine("- **Deal Safety Score:** ${scan.dealSafetyScore}/100")
        sb.appendLine("- **Payment Terms:** Net-${scan.paymentDueDays} | **Kill Fee:** ${scan.killFeePercent}%")
        sb.appendLine(
            "- **Take-Home Rate (Projected):** $${scan.simulation.effectiveHourlyRate.toInt()}/hr " +
                "(Nominal $${scan.simulation.nominalHourlyRate.toInt()}/hr)",
        )
        sb.appendLine()
        sb.appendLine("## 8-Pillar Clause Findings & Counter-Clauses")
        scan.findings.forEach { finding ->
            sb.appendLine("### ${finding.clauseCode} — ${finding.pillar.name} [${finding.severity.name}]")
            sb.appendLine("- **Excerpt:** ${finding.matchedExcerpt}")
            sb.appendLine("- **Risk:** ${finding.summary}")
            sb.appendLine("- **Suggested Redline:** ${finding.counterClause}")
            sb.appendLine()
        }
        return sb.toString()
    }

    fun toVaultCsv(scans: List<ContractScanResult>): String {
        val header = listOf(
            "ID",
            "Title",
            "Client",
            "Preset",
            "SafetyScore",
            "NetDays",
            "KillFeePct",
            "EffectiveRateUsd",
        ).joinToString(",") { CsvSanitizer.escapeCell(it) }

        val rows = scans.map { scan ->
            listOf(
                scan.id,
                scan.title,
                scan.clientName,
                scan.preset.name,
                scan.dealSafetyScore.toString(),
                scan.paymentDueDays.toString(),
                scan.killFeePercent.toString(),
                scan.simulation.effectiveHourlyRate.toInt().toString(),
            ).joinToString(",") { CsvSanitizer.escapeCell(it) }
        }
        return (listOf(header) + rows).joinToString("\n")
    }
}
