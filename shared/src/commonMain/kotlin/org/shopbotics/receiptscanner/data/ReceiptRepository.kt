package org.shopbotics.receiptscanner.data

import kotlinx.coroutines.CancellationException
import org.shopbotics.receiptscanner.model.ReceiptResponse
import org.shopbotics.receiptscanner.model.SavedReceipt

class ReceiptRepository(
    private val remoteDataSource: RemoteReceiptDataSource
) {
    suspend fun scan(imageBytes: ByteArray, fileName: String): Result<ReceiptResponse> {
        return try {
            val result = remoteDataSource.scan(imageBytes, fileName)
            Result.success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun confirmReceipt(
        vendor: String,
        date: String,
        total: Double,
        needsReview: Boolean,
        reviewReason: String?
    ): Result<SavedReceipt> {
        return try {
            val result =
                remoteDataSource.confirmReceipt(vendor, date, total, needsReview, reviewReason)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}