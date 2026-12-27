package com.northfield.clausecraft.domain

data class SampleContract(
    val id: String,
    val title: String,
    val clientName: String,
    val preset: IndustryPreset,
    val baseFeeUsd: Double,
    val estimatedHours: Double,
    val text: String,
)

object SampleContracts {
    val ugcBrandTrap = SampleContract(
        id = "sample_ugc_trap",
        title = "Summer Skincare UGC Retainer",
        clientName = "Lumina Glow Labs",
        preset = IndustryPreset.UGC_CREATOR,
        baseFeeUsd = 1800.0,
        estimatedHours = 15.0,
        text = """
            CREATOR SERVICES AGREEMENT — LUMINA GLOW LABS
            1. Compensation: Brand shall pay Creator a flat fee of $1,800 within Net 60 days
            after final campaign launch and verified invoice approval.
            2. Intellectual Property: All deliverables, raw footage, and scripts shall be deemed
            a work made for hire, and Creator hereby irrevocably assigns all right, title,
            and interest worldwide in perpetuity without further compensation, including
            paid social whitelisting rights.
            3. Revisions: Creator agrees to provide unlimited revisions at Brand's sole
            discretion until final creative sign-off.
            4. Exclusivity: Creator shall not promote or partner with any skincare, wellness,
            or beauty category competitor for 12 months following termination.
            5. Liability & Portfolio: Creator agrees to indemnify and hold harmless Brand from
            all claims, damages, and legal fees without cap. Creator may not display
            deliverables in any public portfolio without prior written consent.
        """.trimIndent(),
    )

    val designSow = SampleContract(
        id = "sample_design_sow",
        title = "Fintech Onboarding UI/UX SOW",
        clientName = "RelayPay Technologies",
        preset = IndustryPreset.DESIGN_STUDIO,
        baseFeeUsd = 4200.0,
        estimatedHours = 30.0,
        text = """
            STATEMENT OF WORK — RELAYPAY DESIGN REFRESH
            1. Fee & Payment: Fixed fee of $4,200 invoiced on completion, payable Net 45 days.
            No cancellation or kill fee applies if Client pauses prior to milestone sign-off.
            2. Ownership: Background design systems remain Studio property; final Figma screens
            transfer upon full payment.
            3. Revisions: Up to 3 rounds of revisions are included, subject to additional
            stakeholder review cycles as reasonably requested.
            4. Confidentiality & Indemnity: Studio shall indemnify Client for third-party IP
            claims. Studio may showcase anonymized screenshots after launch with attribution.
        """.trimIndent(),
    )

    val balancedStudioMsa = SampleContract(
        id = "sample_balanced_msa",
        title = "Q3 Product Launch Motion MSA",
        clientName = "Kestrel Audio Co.",
        preset = IndustryPreset.DESIGN_STUDIO,
        baseFeeUsd = 3600.0,
        estimatedHours = 24.0,
        text = """
            MASTER STUDIO AGREEMENT — KESTREL AUDIO
            1. Payment Terms: Total fee $3,600 (50% deposit, 50% Net 15 upon delivery).
            Past-due balances accrue a 1.5% monthly late fee.
            2. Kill Fee: If Client cancels after kickoff, Client pays a 25% kill fee plus
            all completed milestone hours.
            3. Intellectual Property: Ownership of final approved deliverables transfers strictly
            upon full payment; working source files and pre-existing tools remain Studio
            property. Limited 2-year promotional license for paid ads.
            4. Revisions: Includes maximum 2 rounds of consolidated revisions; extra rounds
            billed at $150/hour.
            5. Liability & Portfolio: Total aggregate liability is capped at fees actually paid
            under this SOW. Creator retains non-exclusive portfolio and case-study rights.
        """.trimIndent(),
    )

    val all = listOf(ugcBrandTrap, designSow, balancedStudioMsa)
}
