package org.shopbotics.receiptscanner.model

import kotlinx.serialization.Serializable

@Serializable
data class AgentRequest(
    val question: String,
    val history: List<HistoryMessage> = emptyList()
)