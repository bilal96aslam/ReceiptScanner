package org.shopbotics.receiptscanner.agent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.shopbotics.receiptscanner.data.RemoteReceiptDataSource

data class ChatMessage(val text: String, val isUser: Boolean)

class AgentVM(
    private val dataSource: RemoteReceiptDataSource
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun ask(question: String) {
        _messages.value += ChatMessage(question, isUser = true)
        _isLoading.value = true

        viewModelScope.launch {
            try {
                val answer = dataSource.askAgent(question)
                _messages.value += ChatMessage(answer, isUser = false)
            } catch (e: Exception) {
                _messages.value += ChatMessage("Error: ${e.message}", isUser = false)
            } finally {
                _isLoading.value = false
            }
        }
    }
}