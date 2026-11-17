package org.shopbotics.receiptscanner.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.shopbotics.receiptscanner.TokenStore
import org.shopbotics.receiptscanner.data.RemoteReceiptDataSource
import org.shopbotics.receiptscanner.model.AuthResponse

sealed class LoginUiState {
    data object Idle : LoginUiState()
    data object Loading : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}

class LoginVM(
    private val dataSource: RemoteReceiptDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        submit(onSuccess) { dataSource.login(email, password) }
    }

    fun register(email: String, password: String, onSuccess: () -> Unit) {
        submit(onSuccess) { dataSource.register(email, password) }
    }

    private fun submit(onSuccess: () -> Unit, call: suspend () -> AuthResponse) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            try {
                val response = call()
                TokenStore.token = response.token
                _uiState.value = LoginUiState.Idle
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error(e.message ?: "Something went wrong")
            }
        }
    }
}