package org.shopbotics.receiptscanner.model

import kotlinx.serialization.Serializable

@Serializable
data class UsageInfo(
    val email: String,
    val daily_calls: Int,
    val daily_limit: Int,
    val calls_remaining: Int
)