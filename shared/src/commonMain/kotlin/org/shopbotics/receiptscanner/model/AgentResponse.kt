package org.shopbotics.receiptscanner.model

import kotlinx.serialization.Serializable

@Serializable
data class AgentResponse(
    val answer: String,
    val history: List<HistoryMessage> = emptyList()
)

@Serializable
data class HistoryMessage(
    val role: String,
    val text: String
)