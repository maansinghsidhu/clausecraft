package com.northfield.clausecraft.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.clausecraft.domain.ContractScanResult
import com.northfield.clausecraft.domain.RiskSeverity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class ContractAiAnalyzer(
    private val context: Context,
) {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    suspend fun generateRedlinePacket(
        scan: ContractScanResult,
        attachedPdfBytes: ByteArray? = null,
        attachedImage: Bitmap? = null,
    ): AiRedlinePacket = withContext(Dispatchers.IO) {
        val firebaseReady = runCatching {
            FirebaseApp.getApps(context.applicationContext).isNotEmpty()
        }.getOrDefault(false)

        if (!firebaseReady) {
            return@withContext buildDeterministicFallback(scan)
        }

        runCatching {
            val schema = Schema.obj(
                properties = mapOf(
                    "executiveSummary" to Schema.string("Concise 2-sentence creator contract risk brief"),
                    "negotiationPriority" to Schema.string("Top 3 deal terms to negotiate first"),
                    "ipCarveOutClause" to Schema.string("Ready-to-paste IP carve-out counter-clause"),
                    "killFeeClause" to Schema.string("Ready-to-paste kill-fee insertion clause"),
                    "revisionCapClause" to Schema.string("Ready-to-paste revision cap and overage clause"),
                    "netPaymentAddendum" to Schema.string("Ready-to-paste Net-15/30 late-fee payment addendum"),
                    "redlines" to Schema.array(
                        items = Schema.obj(
                            properties = mapOf(
                                "pillarCode" to Schema.string("CL-01 to CL-08 code"),
                                "clauseTitle" to Schema.string("Short clause heading"),
                                "riskReason" to Schema.string("Why this clause hurts the creator"),
                                "proposedRedline" to Schema.string("Replacement legal-plain-English clause"),
                                "clientFriendlyEmailNote" to Schema.string("Polite 1-sentence negotiation note"),
                            ),
                        ),
                    ),
                ),
            )

            val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                modelName = "gemini-2.5-flash",
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                    responseSchema = schema
                    temperature = 0.25f
                },
            )

            val promptContent = content {
                if (attachedPdfBytes != null && attachedPdfBytes.size <= MAX_INLINE_PDF_BYTES) {
                    inlineData(bytes = attachedPdfBytes, mimeType = "application/pdf")
                }
                if (attachedImage != null) {
                    image(attachedImage)
                }
                text(buildPromptText(scan))
            }

            val response = model.generateContent(promptContent)
            val rawJson = response.text?.trim().orEmpty()
            if (rawJson.isBlank()) {
                buildDeterministicFallback(scan)
            } else {
                json.decodeFromString<AiRedlinePacket>(rawJson).copy(isOfflineFallback = false)
            }
        }.getOrElse {
            buildDeterministicFallback(scan)
        }
    }

    private fun buildPromptText(scan: ContractScanResult): String {
        val flaggedSummary = scan.findings
            .filter { it.severity != RiskSeverity.SAFE }
            .joinToString("\n") { "${it.clauseCode} (${it.severity}): ${it.summary}" }

        return """
            You are ClauseCraft, a pragmatic commercial contract advisor for independent creators and studios.
            Analyze the deal below for discipline=${scan.preset.name}, score=${scan.dealSafetyScore}/100,
                fee=$${scan.simulationInput.baseFeeUsd.toInt()}, net=${scan.paymentDueDays}d,
                killFee=${scan.killFeePercent}%.
            Produce structured JSON redlines (informational negotiation language, not formal legal advice).
            Flagged local rules:
            $flaggedSummary

            Contract text:
            ${scan.rawText.take(16_000)}
        """.trimIndent()
    }

    fun buildDeterministicFallback(scan: ContractScanResult): AiRedlinePacket {
        val prioritized = scan.findings
            .sortedByDescending { it.scorePenalty }
            .filter { it.severity != RiskSeverity.SAFE }
            .ifEmpty { scan.findings.take(3) }

        val redlines = prioritized.take(4).map { finding ->
            AiClauseRedline(
                pillarCode = finding.clauseCode,
                clauseTitle = finding.pillar.name.replace('_', ' '),
                riskReason = finding.summary,
                proposedRedline = finding.counterClause,
                clientFriendlyEmailNote = "To keep our timeline and deliverables aligned, we use standard " +
                    "${finding.clauseCode} terms protecting both parties on payment and usage scope.",
            )
        }

        val ipClause = scan.findings.firstOrNull { it.clauseCode == "CL-01" }?.counterClause
            ?: "Ownership of final deliverables transfers strictly upon receipt of full payment."
        val killClause = scan.findings.firstOrNull { it.clauseCode == "CL-03" }?.counterClause
            ?: "A 25% kill fee applies if Client cancels or pauses after kickoff."
        val revClause = scan.findings.firstOrNull { it.clauseCode == "CL-06" }?.counterClause
            ?: "Includes up to 2 consolidated revision rounds; additional rounds billed hourly."
        val netClause = scan.findings.firstOrNull { it.clauseCode == "CL-04" }?.counterClause
            ?: "Invoices payable Net-15 with a 1.5% monthly late fee on overdue balances."

        return AiRedlinePacket(
            executiveSummary = "${scan.title} scored ${scan.dealSafetyScore}/100 for ${scan.preset.name}. " +
                "Projected take-home rate drops to $${scan.simulation.effectiveHourlyRate.toInt()}/hr " +
                "under ${scan.simulationInput.projectedRevisions} revision rounds " +
                "and Net-${scan.paymentDueDays} terms.",
            negotiationPriority = prioritized.take(3)
                .joinToString(" • ") { "${it.clauseCode}: ${it.pillar.name.replace('_', ' ')}" },
            ipCarveOutClause = ipClause,
            killFeeClause = killClause,
            revisionCapClause = revClause,
            netPaymentAddendum = netClause,
            redlines = redlines,
            isOfflineFallback = true,
        )
    }

    companion object {
        private const val MAX_INLINE_PDF_BYTES = 18 * 1024 * 1024
    }
}
