package org.shopbotics.receiptscanner.agent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.shopbotics.receiptscanner.data.RemoteReceiptDataSource
import org.shopbotics.receiptscanner.model.HistoryMessage
import org.shopbotics.receiptscanner.model.UsageInfo

data class ChatMessage(val text: String, val isUser: Boolean)

class AgentVM(
    private val dataSource: RemoteReceiptDataSource
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _usage = MutableStateFlow<UsageInfo?>(null)
    val usage = _usage.asStateFlow()

    private val _history = MutableStateFlow<List<HistoryMessage>>(emptyList())

    init {
        loadUsage()
    }

    fun ask(question: String) {
        _messages.value += ChatMessage(question, isUser = true)
        _isLoading.value = true

        viewModelScope.launch {
            try {
                val response = dataSource.askAgent(question, _history.value)
                _history.value = response.history
                _messages.value += ChatMessage(response.answer, isUser = false)
            } catch (e: Exception) {
                _messages.value += ChatMessage("Error: ${e.message}", isUser = false)
            } finally {
                _isLoading.value = false
                loadUsage()
            }
        }
    }

    fun loadUsage() {
        viewModelScope.launch {
            try {
                _usage.value = dataSource.getUsage()
            } catch (e: Exception) {
                // silent fail, usage display is non-critical
            }
        }
    }
}