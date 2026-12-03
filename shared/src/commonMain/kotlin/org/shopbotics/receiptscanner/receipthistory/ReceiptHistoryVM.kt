package org.shopbotics.receiptscanner.receipthistory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.shopbotics.receiptscanner.model.ReceiptResponse

class ReceiptHistoryVM(
    private val repository: ReceiptHistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HistoryUiState>(HistoryUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _exportData = MutableStateFlow<ByteArray?>(null)
    val exportData = _exportData.asStateFlow()

    private val _exportError = MutableStateFlow<String?>(null)

    fun loadReceipts() {
        viewModelScope.launch {
            _uiState.value = HistoryUiState.Loading
            repository.getReceipts()
                .onSuccess { _uiState.value = HistoryUiState.Success(it) }
                .onFailure { _uiState.value = HistoryUiState.Error(it.message ?: "Unknown error") }
        }
    }

    fun exportReceipts() {
        viewModelScope.launch {
            try {
                val bytes = repository.exportReceipts()
                _exportData.value = bytes
            } catch (e: Exception) {
                _exportError.value = e.message ?: "Export failed"
            }
        }
    }

    fun clearExport() {
        _exportData.value = null
    }
}

sealed class HistoryUiState {
    object Loading : HistoryUiState()
    data class Success(val receipts: List<ReceiptResponse>) : HistoryUiState()
    data class Error(val message: String) : HistoryUiState()
}
