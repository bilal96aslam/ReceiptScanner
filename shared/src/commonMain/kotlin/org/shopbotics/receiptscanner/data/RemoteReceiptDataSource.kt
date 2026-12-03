package org.shopbotics.receiptscanner.data

import org.shopbotics.receiptscanner.model.AgentResponse
import org.shopbotics.receiptscanner.model.AuthResponse
import org.shopbotics.receiptscanner.model.HistoryMessage
import org.shopbotics.receiptscanner.model.ReceiptResponse
import org.shopbotics.receiptscanner.model.SavedReceipt
import org.shopbotics.receiptscanner.model.UsageInfo

interface RemoteReceiptDataSource {
    suspend fun scan(
        imageBytes: ByteArray,
        fileName: String
    ): ReceiptResponse

    suspend fun getReceipts(): List<ReceiptResponse>

    suspend fun confirmReceipt(
        vendor: String,
        date: String,
        total: Double,
        needsReview: Boolean,
        reviewReason: String?
    ): SavedReceipt

    suspend fun register(email: String, password: String): AuthResponse
    suspend fun login(email: String, password: String): AuthResponse
    suspend fun askAgent(question: String, history: List<HistoryMessage>): AgentResponse
    suspend fun getUsage(): UsageInfo
    suspend fun exportReceipts(): ByteArray
}