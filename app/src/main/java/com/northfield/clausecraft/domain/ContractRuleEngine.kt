package com.northfield.clausecraft.domain

import java.util.Locale
import kotlin.math.roundToInt

object ContractRuleEngine {
    const val MAX_CONTRACT_CHARS = 250_000

    private val netDaysRegex = Regex("""net[- ]?(\d{1,3})\s*(?:days?)?""", RegexOption.IGNORE_CASE)
    private val killFeePctRegex = Regex(
        """(\d{1,3})\s*%\s*(?:kill\s*fee|cancellation\s*fee)|""" +
            """(?:kill\s*fee|cancellation\s*fee)[^.\n]{0,40}?(\d{1,3})\s*%""",
        RegexOption.IGNORE_CASE,
    )
    private val dollarFeeRegex = Regex("""\$\s*([0-9][0-9,]{2,8})(?:\.\d{2})?""")

    fun analyze(
        id: String,
        title: String,
        clientName: String,
        rawText: String,
        preset: IndustryPreset,
        overrideInput: DealSimulationInput? = null,
        createdAtEpochMs: Long = System.currentTimeMillis(),
    ): ContractScanResult {
        val boundedText = rawText.take(MAX_CONTRACT_CHARS).trim()
        val segments = segmentClauses(boundedText)

        val detectedNetDays = extractNetDays(boundedText)
        val detectedKillFeePct = extractKillFeePercent(boundedText)
        val detectedFeeUsd = extractFirstFeeUsd(boundedText)

        val findings = listOf(
            evaluateWorkForHireIp(segments, boundedText),
            evaluatePerpetualLicense(segments, boundedText),
            evaluateKillFee(segments, boundedText, detectedKillFeePct),
            evaluateNetTerms(segments, boundedText, detectedNetDays, preset),
            evaluateNonCompete(segments, boundedText),
            evaluateRevisions(segments, boundedText),
            evaluateIndemnity(segments, boundedText),
            evaluatePortfolioRights(segments, boundedText),
        )

        val totalPenalty = findings.sumOf { it.scorePenalty }
        val safetyScore = (100 - totalPenalty).coerceIn(5, 100)

        val baseSimInput = overrideInput ?: DealSimulationInput(
            baseFeeUsd = detectedFeeUsd ?: 2400.0,
            estimatedHours = presetBasedHours(detectedFeeUsd ?: 2400.0, preset),
            includedRevisions = if (hasUnlimitedRevisions(boundedText)) 0 else 2,
            projectedRevisions = if (hasUnlimitedRevisions(boundedText)) 5 else 2,
            hoursPerExtraRevision = preset.defaultHoursPerExtraRevision,
            netDays = detectedNetDays,
            killFeePercent = detectedKillFeePct,
            preset = preset,
        )

        val simResult = ScopeCreepCalculator.simulate(baseSimInput)

        return ContractScanResult(
            id = id,
            title = title.ifBlank { "Untitled Contract" },
            clientName = clientName.ifBlank { "Client" },
            preset = preset,
            rawText = boundedText,
            dealSafetyScore = safetyScore,
            findings = findings,
            simulation = simResult,
            simulationInput = baseSimInput,
            paymentDueDays = baseSimInput.netDays,
            killFeePercent = baseSimInput.killFeePercent,
            hasKillFee = baseSimInput.killFeePercent > 0,
            createdAtEpochMs = createdAtEpochMs,
        )
    }

    private fun presetBasedHours(feeUsd: Double, preset: IndustryPreset): Double {
        return (feeUsd / preset.targetHourlyRateUsd).coerceIn(4.0, 200.0).roundToInt().toDouble()
    }

    private fun segmentClauses(text: String): List<String> {
        if (text.isBlank()) return emptyList()
        return text
            .split(Regex("""(?<=[.!?])\s+|\n+"""))
            .map { it.trim() }
            .filter { it.length >= 8 }
    }

    private fun findExcerpt(segments: List<String>, keywords: List<String>, fallback: String): String {
        val hit = segments.firstOrNull { seg ->
            val lower = seg.lowercase(Locale.ROOT)
            keywords.any { lower.contains(it) }
        }
        return hit?.take(220) ?: fallback
    }

    private fun extractNetDays(text: String): Int {
        val match = netDaysRegex.find(text) ?: return 30
        val days = match.groupValues[1].toIntOrNull() ?: 30
        return days.coerceIn(0, 180)
    }

    private fun extractKillFeePercent(text: String): Int {
        val lower = text.lowercase(Locale.ROOT)
        if (lower.contains("no cancellation or kill fee") || lower.contains("no kill fee")) {
            return 0
        }
        val match = killFeePctRegex.find(text)
        if (match != null) {
            val g1 = match.groupValues[1].toIntOrNull()
            val g2 = match.groupValues[2].toIntOrNull()
            return (g1 ?: g2 ?: 25).coerceIn(0, 100)
        }
        if (lower.contains("kill fee") || lower.contains("cancellation fee")) {
            return 25
        }
        return 0
    }

    private fun extractFirstFeeUsd(text: String): Double? {
        val match = dollarFeeRegex.find(text) ?: return null
        val cleaned = match.groupValues[1].replace(",", "")
        return cleaned.toDoubleOrNull()?.coerceIn(100.0, 1_000_000.0)
    }

    private fun hasUnlimitedRevisions(text: String): Boolean {
        val lower = text.lowercase(Locale.ROOT)
        return lower.contains("unlimited revision") ||
            lower.contains("sole discretion") ||
            lower.contains("as reasonably requested")
    }

    private fun evaluateWorkForHireIp(segments: List<String>, text: String): ClauseFinding {
        val lower = text.lowercase(Locale.ROOT)
        val hasTransferOnFullPayment = lower.contains("upon full payment") ||
            lower.contains("strictly upon full payment")
        val hasWorkForHire = lower.contains("work made for hire") ||
            lower.contains("work for hire") ||
            lower.contains("irrevocably assigns all right")

        val (severity, penalty, summary, impact) = when {
            hasWorkForHire && !hasTransferOnFullPayment -> Quad(
                RiskSeverity.TRAP,
                16,
                "Blanket work-for-hire assignment transfers raw files and pre-existing tools before payment clears.",
                "Risks losing reusable templates, raw footage, and unpaid work leverage.",
            )
            hasWorkForHire && hasTransferOnFullPayment -> Quad(
                RiskSeverity.CAUTION,
                6,
                "Assignment is conditioned on full payment, though raw source files should stay excluded.",
                "Moderate IP exposure if background tools aren't carved out.",
            )
            hasTransferOnFullPayment -> Quad(
                RiskSeverity.SAFE,
                0,
                "IP transfers strictly upon full payment while Studio background tools remain protected.",
                "Preserves payment leverage and reusable IP.",
            )
            else -> Quad(
                RiskSeverity.CAUTION,
                5,
                "IP transfer trigger is unspecified; clarify whether rights transfer only upon final payment.",
                "Ambiguous ownership prior to final invoice settlement.",
            )
        }

        return ClauseFinding(
            pillar = ClausePillar.WORK_FOR_HIRE_IP,
            clauseCode = ClausePillar.WORK_FOR_HIRE_IP.clauseCode,
            severity = severity,
            scorePenalty = penalty,
            matchedExcerpt = findExcerpt(
                segments,
                listOf("work made for hire", "work for hire", "intellectual property", "assigns", "ownership"),
                "No explicit IP ownership trigger clause detected.",
            ),
            summary = summary,
            financialImpact = impact,
            counterClause = "Ownership of final approved deliverables transfers to Client strictly upon receipt " +
                "of full payment. Creator retains all pre-existing tools, raw working files, and know-how.",
            detected = hasWorkForHire || hasTransferOnFullPayment,
        )
    }

    private fun evaluatePerpetualLicense(segments: List<String>, text: String): ClauseFinding {
        val lower = text.lowercase(Locale.ROOT)
        val hasPerpetual = lower.contains("in perpetuity") ||
            lower.contains("perpetual") ||
            lower.contains("worldwide, royalty-free") ||
            lower.contains("paid social whitelisting") ||
            lower.contains("without further compensation")
        val hasTimeLimited = lower.contains("year promotional license") ||
            lower.contains("months license") ||
            lower.contains("limited license")

        val (severity, penalty, summary, impact) = when {
            hasPerpetual && !hasTimeLimited -> Quad(
                RiskSeverity.TRAP,
                14,
                "Perpetual worldwide & paid-whitelisting rights granted for a single flat fee.",
                "Forfeits 30%–120% in recurring ad-usage licensing renewals.",
            )
            hasTimeLimited -> Quad(
                RiskSeverity.SAFE,
                0,
                "Usage license is time-bounded rather than perpetual.",
                "Protects future renewal & ad-spend usage fees.",
            )
            else -> Quad(
                RiskSeverity.CAUTION,
                4,
                "License duration and paid-ads usage scope are unstated.",
                "Potential dispute if client runs paid ads using organic deliverables.",
            )
        }

        return ClauseFinding(
            pillar = ClausePillar.PERPETUAL_LICENSE,
            clauseCode = ClausePillar.PERPETUAL_LICENSE.clauseCode,
            severity = severity,
            scorePenalty = penalty,
            matchedExcerpt = findExcerpt(
                segments,
                listOf("perpetuity", "perpetual", "whitelisting", "license", "worldwide"),
                "No explicit media-usage duration cap found.",
            ),
            summary = summary,
            financialImpact = impact,
            counterClause = "Client receives a non-exclusive organic usage license for 12 months. Paid media " +
                "whitelisting or perpetual buyout requires a separate usage fee addendum (+35%/quarter).",
            detected = hasPerpetual || hasTimeLimited,
        )
    }

    private fun evaluateKillFee(segments: List<String>, text: String, killFeePct: Int): ClauseFinding {
        val lower = text.lowercase(Locale.ROOT)
        val explicitZero = lower.contains("no cancellation or kill fee") || lower.contains("no kill fee")
        val (severity, penalty, summary, impact) = when {
            explicitZero || killFeePct == 0 -> Quad(
                RiskSeverity.TRAP,
                14,
                "No kill fee protects reserved calendar time if Client cancels mid-project.",
                "Up to 100% uncompensated opportunity loss on abrupt cancellation.",
            )
            killFeePct < 20 -> Quad(
                RiskSeverity.CAUTION,
                6,
                "Kill fee ($killFeePct%) is below standard 25% studio reservation baseline.",
                "Partial downside protection on mid-sprint cancellation.",
            )
            else -> Quad(
                RiskSeverity.SAFE,
                0,
                "Strong $killFeePct% kill fee protects booked studio capacity.",
                "Floors downside revenue on client cancellation.",
            )
        }

        return ClauseFinding(
            pillar = ClausePillar.KILL_FEE,
            clauseCode = ClausePillar.KILL_FEE.clauseCode,
            severity = severity,
            scorePenalty = penalty,
            matchedExcerpt = findExcerpt(
                segments,
                listOf("kill fee", "cancellation", "terminates"),
                "Missing kill-fee / cancellation compensation clause.",
            ),
            summary = summary,
            financialImpact = impact,
            counterClause = "If Client cancels or pauses this engagement after kickoff for reasons unrelated " +
                "to Creator breach, Client pays a 25% kill fee plus 100% of completed hours.",
            detected = killFeePct > 0 || explicitZero,
        )
    }

    private fun evaluateNetTerms(
        segments: List<String>,
        text: String,
        netDays: Int,
        preset: IndustryPreset,
    ): ClauseFinding {
        val lower = text.lowercase(Locale.ROOT)
        val hasLateFee = lower.contains("late fee") || lower.contains("interest")
        val (severity, penalty, summary, impact) = when {
            netDays >= 45 -> Quad(
                RiskSeverity.TRAP,
                12,
                "Extended Net-$netDays payout window shifts client financing onto you " +
                    "with ${if (hasLateFee) "minor" else "no"} late penalty.",
                "Delays cashflow by ${netDays - 15}+ days and increases collection risk.",
            )
            netDays > preset.maxAcceptableNetDays || !hasLateFee -> Quad(
                RiskSeverity.CAUTION,
                5,
                "Net-$netDays terms lack a late-payment interest clause.",
                "No financial deterrent against slow accounts-payable cycles.",
            )
            else -> Quad(
                RiskSeverity.SAFE,
                0,
                "Fast Net-$netDays schedule with late-fee enforcement keeps cashflow healthy.",
                "Minimal working-capital drag.",
            )
        }

        return ClauseFinding(
            pillar = ClausePillar.NET_PAYMENT_TERMS,
            clauseCode = ClausePillar.NET_PAYMENT_TERMS.clauseCode,
            severity = severity,
            scorePenalty = penalty,
            matchedExcerpt = findExcerpt(
                segments,
                listOf("net ", "payment", "invoice", "late fee"),
                "Default Net-$netDays payment assumption applied.",
            ),
            summary = summary,
            financialImpact = impact,
            counterClause = "Invoices are due Net-15 from delivery (50% deposit prior to kickoff). Undisputed " +
                "overdue balances accrue 1.5% monthly interest and pause deliverable usage rights.",
            detected = netDaysRegex.containsMatchIn(text),
        )
    }

    private fun evaluateNonCompete(segments: List<String>, text: String): ClauseFinding {
        val lower = text.lowercase(Locale.ROOT)
        val hasExclusivity = lower.contains("non-compete") ||
            lower.contains("exclusivity") ||
            lower.contains("shall not promote") ||
            lower.contains("competitor")
        val hasBroadWindow = lower.contains("12 months") || lower.contains("24 months") || lower.contains("any ")

        val (severity, penalty, summary, impact) = when {
            hasExclusivity && hasBroadWindow -> Quad(
                RiskSeverity.TRAP,
                12,
                "Broad multi-month category exclusivity locks out competing brand revenue without a retainer.",
                "Blocks significant recurring income across your core niche.",
            )
            hasExclusivity -> Quad(
                RiskSeverity.CAUTION,
                6,
                "Exclusivity restriction detected; narrow named competitors and shorten window to 30–60 days.",
                "Restricts overlapping client bookings.",
            )
            else -> Quad(
                RiskSeverity.SAFE,
                0,
                "No restrictive non-compete or uncompensated category lock-out detected.",
                "Full freedom to serve adjacent clients.",
            )
        }

        return ClauseFinding(
            pillar = ClausePillar.NON_COMPETE_EXCLUSIVITY,
            clauseCode = ClausePillar.NON_COMPETE_EXCLUSIVITY.clauseCode,
            severity = severity,
            scorePenalty = penalty,
            matchedExcerpt = findExcerpt(
                segments,
                listOf("exclusivity", "non-compete", "competitor", "shall not promote"),
                "No category exclusivity restriction detected.",
            ),
            summary = summary,
            financialImpact = impact,
            counterClause = "Any category exclusivity is limited to 30 days post-launch for up to three " +
                "named direct competitors and requires a +40% exclusivity retainer fee.",
            detected = hasExclusivity,
        )
    }

    private fun evaluateRevisions(segments: List<String>, text: String): ClauseFinding {
        val lower = text.lowercase(Locale.ROOT)
        val unlimited = hasUnlimitedRevisions(text)
        val capped = lower.contains("maximum 2 rounds") ||
            lower.contains("2 rounds") ||
            lower.contains("extra rounds billed")

        val (severity, penalty, summary, impact) = when {
            unlimited -> Quad(
                RiskSeverity.TRAP,
                15,
                "Unlimited or open-ended revision language lets scope double while pay stays flat.",
                "Can cut effective hourly rate by 40%–65% during stakeholder loops.",
            )
            capped -> Quad(
                RiskSeverity.SAFE,
                0,
                "Revisions are clearly capped with paid overage rates.",
                "Protects effective hourly yield against scope creep.",
            )
            else -> Quad(
                RiskSeverity.CAUTION,
                5,
                "Revision rounds lack an explicit overage hourly rate.",
                "Risk of unpaid extra revision cycles.",
            )
        }

        return ClauseFinding(
            pillar = ClausePillar.UNLIMITED_REVISIONS,
            clauseCode = ClausePillar.UNLIMITED_REVISIONS.clauseCode,
            severity = severity,
            scorePenalty = penalty,
            matchedExcerpt = findExcerpt(
                segments,
                listOf("revision", "sole discretion", "sign-off", "review cycles"),
                "Revision cap not explicitly defined.",
            ),
            summary = summary,
            financialImpact = impact,
            counterClause = "Fee includes up to 2 rounds of consolidated written revisions delivered within " +
                "5 business days. Additional rounds or scope pivots are billed at Creator's standard hourly rate.",
            detected = unlimited || capped || lower.contains("revision"),
        )
    }

    private fun evaluateIndemnity(segments: List<String>, text: String): ClauseFinding {
        val lower = text.lowercase(Locale.ROOT)
        val hasIndemnify = lower.contains("indemnify") || lower.contains("hold harmless") || lower.contains("liability")
        val hasCap = lower.contains("capped at fees") ||
            lower.contains("limited to fees") ||
            lower.contains("not exceed")

        val (severity, penalty, summary, impact) = when {
            hasIndemnify && !hasCap -> Quad(
                RiskSeverity.TRAP,
                10,
                "Uncapped indemnity exposes personal assets far beyond the contract fee.",
                "Unlimited legal-fee exposure on third-party claims.",
            )
            hasIndemnify && hasCap -> Quad(
                RiskSeverity.SAFE,
                0,
                "Liability is properly capped at fees paid under the agreement.",
                "Personal downside strictly bounded.",
            )
            else -> Quad(
                RiskSeverity.CAUTION,
                4,
                "No mutual liability cap found; insert a cap equal to fees received.",
                "Standard commercial protection missing.",
            )
        }

        return ClauseFinding(
            pillar = ClausePillar.INDEMNITY_CAP,
            clauseCode = ClausePillar.INDEMNITY_CAP.clauseCode,
            severity = severity,
            scorePenalty = penalty,
            matchedExcerpt = findExcerpt(
                segments,
                listOf("indemnify", "liability", "hold harmless", "capped"),
                "No explicit liability cap clause detected.",
            ),
            summary = summary,
            financialImpact = impact,
            counterClause = "Each party's aggregate liability under this Agreement shall not exceed the total " +
                "fees actually paid to Creator under the applicable SOW, excluding willful misconduct.",
            detected = hasIndemnify,
        )
    }

    private fun evaluatePortfolioRights(segments: List<String>, text: String): ClauseFinding {
        val lower = text.lowercase(Locale.ROOT)
        val blocked = lower.contains("may not display") ||
            lower.contains("without prior written consent") ||
            lower.contains("strictly prohibited from showcasing")
        val allowed = lower.contains("portfolio") && !blocked

        val (severity, penalty, summary, impact) = when {
            blocked -> Quad(
                RiskSeverity.CAUTION,
                7,
                "Contract restricts displaying completed work in your portfolio without written approval.",
                "Blocks future client acquisition & case-study proof.",
            )
            allowed -> Quad(
                RiskSeverity.SAFE,
                0,
                "Portfolio & case-study display rights are preserved.",
                "Supports organic creator outbound & inbound pipeline.",
            )
            else -> Quad(
                RiskSeverity.CAUTION,
                3,
                "Portfolio display rights are unmentioned under NDA confidentiality terms.",
                "Clarify right to showcase work once publicly launched.",
            )
        }

        return ClauseFinding(
            pillar = ClausePillar.PORTFOLIO_RIGHTS,
            clauseCode = ClausePillar.PORTFOLIO_RIGHTS.clauseCode,
            severity = severity,
            scorePenalty = penalty,
            matchedExcerpt = findExcerpt(
                segments,
                listOf("portfolio", "showcase", "case-study", "written consent"),
                "Portfolio showcase rights not explicitly granted.",
            ),
            summary = summary,
            financialImpact = impact,
            counterClause = "Following Client's public launch of the deliverables, Creator may display the " +
                "finished work and brief project context in Creator's portfolio and award submissions.",
            detected = blocked || allowed,
        )
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
