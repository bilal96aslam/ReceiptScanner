package org.shopbotics.receiptscanner.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import org.shopbotics.receiptscanner.TokenStore
import org.shopbotics.receiptscanner.agent.AgentScreen
import org.shopbotics.receiptscanner.login.LoginScreen
import org.shopbotics.receiptscanner.receipthistory.ReceiptHistoryScreen
import org.shopbotics.receiptscanner.scanner.ReceiptScannerScreen

@Composable
@Preview
fun App() {
    var loggedIn by remember { mutableStateOf(TokenStore.token != null) }
    var showHistory by rememberSaveable { mutableStateOf(false) }
    var showAgent by remember { mutableStateOf(false) }

    MaterialTheme {
        when {
            showAgent -> AgentScreen(onBack = { showAgent = false })
            showHistory -> ReceiptHistoryScreen(onBack = { showHistory = false })
            !loggedIn -> LoginScreen(onLoggedIn = { loggedIn = true })
            else -> ReceiptScannerScreen(
                onOpenHistory = { showHistory = true },
                onOpenAgent = { showAgent = true },
                onLogout = { loggedIn = false }
            )
        }
    }
}
