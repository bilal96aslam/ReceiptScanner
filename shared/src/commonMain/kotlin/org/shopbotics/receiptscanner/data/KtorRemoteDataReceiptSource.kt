package org.shopbotics.receiptscanner.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import org.shopbotics.receiptscanner.TokenStore
import org.shopbotics.receiptscanner.model.AgentRequest
import org.shopbotics.receiptscanner.model.AgentResponse
import org.shopbotics.receiptscanner.model.AuthRequest
import org.shopbotics.receiptscanner.model.AuthResponse
import org.shopbotics.receiptscanner.model.ConfirmReceiptRequest
import org.shopbotics.receiptscanner.model.HistoryMessage
import org.shopbotics.receiptscanner.model.ReceiptResponse
import org.shopbotics.receiptscanner.model.SavedReceipt
import org.shopbotics.receiptscanner.model.UsageInfo

// private const val BASE_URL = "http://10.0.2.2:8000" // emulator
// private const val BASE_URL = "http://192.168.10.3:8000" // physical device
private const val BASE_URL = "https://receipt-scanner-uk8c.onrender.com"
private const val API_KEY = "my-test-secret-123"

class KtorRemoteDataReceiptSource(
    private val httpClient: HttpClient
) : RemoteReceiptDataSource {

    override suspend fun scan(
        imageBytes: ByteArray,
        fileName: String
    ): ReceiptResponse {
        val response = httpClient.post("$BASE_URL/scan") {
            header("Authorization", "Bearer ${TokenStore.token}")
            setBody(
                MultiPartFormDataContent(
                formData {
                    append("file", imageBytes, Headers.build {
                        append(HttpHeaders.ContentType, "image/jpeg")
                        append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                    })
                }
            ))
        }
        return response.body()
    }

    override suspend fun getReceipts(): List<ReceiptResponse> {
        val response = httpClient.get("$BASE_URL/receipts") {
            header("Authorization", "Bearer ${TokenStore.token}")
        }
        return response.body()
    }

    override suspend fun confirmReceipt(
        vendor: String,
        date: String,
        total: Double,
        needsReview: Boolean,
        reviewReason: String?
    ): SavedReceipt {
        val response = httpClient.post("$BASE_URL/receipts") {
            header("Authorization", "Bearer ${TokenStore.token}")
            contentType(ContentType.Application.Json)
            setBody(
                ConfirmReceiptRequest(
                    vendor = vendor,
                    date = date,
                    total = total,
                    needs_review = needsReview,
                    review_reason = reviewReason
                )
            )
        }
        return response.body()
    }

    override suspend fun register(email: String, password: String): AuthResponse {
        val response = httpClient.post("$BASE_URL/register") {
            contentType(ContentType.Application.Json)
            setBody(AuthRequest(email = email, password = password))
        }
        if (response.status.value == 400) {
            throw Exception("An account with this email already exists.")
        }
        return response.body()
    }

    override suspend fun login(email: String, password: String): AuthResponse {
        val response = httpClient.post("$BASE_URL/login") {
            contentType(ContentType.Application.Json)
            setBody(AuthRequest(email = email, password = password))
        }
        if (response.status.value == 401) {
            throw Exception("Incorrect email or password. Please try again.")
        }
        return response.body()
    }

    override suspend fun askAgent(question: String, history: List<HistoryMessage>): AgentResponse {
        val response = httpClient.post("$BASE_URL/agent") {
            header("Authorization", "Bearer ${TokenStore.token}")
            contentType(ContentType.Application.Json)
            setBody(AgentRequest(question = question, history = history))
        }
        return response.body<AgentResponse>()
    }

    override suspend fun getUsage(): UsageInfo {
        val response = httpClient.get("$BASE_URL/me") {
            header("Authorization", "Bearer ${TokenStore.token}")
        }
        return response.body<UsageInfo>()
    }
}
