package com.northfield.clausecraft.data.ai

import kotlinx.serialization.Serializable

@Serializable
data class AiClauseRedline(
    val pillarCode: String,
    val clauseTitle: String,
    val riskReason: String,
    val proposedRedline: String,
    val clientFriendlyEmailNote: String,
)

@Serializable
data class AiRedlinePacket(
    val executiveSummary: String,
    val negotiationPriority: String,
    val ipCarveOutClause: String,
    val killFeeClause: String,
    val revisionCapClause: String,
    val netPaymentAddendum: String,
    val redlines: List<AiClauseRedline>,
    val isOfflineFallback: Boolean = false,
)
