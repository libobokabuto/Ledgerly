package com.example.shouzhang.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shouzhang.data.LedgerRepository
import com.example.shouzhang.data.local.AccountEntity
import com.example.shouzhang.data.local.LedgerDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class WalletUiState(
    val accounts: List<AccountEntity> = emptyList(),
    val assets: List<AccountEntity> = emptyList(),
    val debts: List<AccountEntity> = emptyList(),
    val netAssetsMinor: Long = 0,
    val negativeCount: Int = 0,
    val debtTotalMinor: Long = 0
)

class WalletViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LedgerRepository(LedgerDatabase.get(application))

    val uiState = repository.accounts
        .map { accounts ->
            val debts = accounts.filter { it.type == "CREDIT" || it.balanceMinor < 0 }
            val assets = accounts.filter { it.type != "CREDIT" && it.balanceMinor >= 0 }
            val negatives = accounts.filter { it.balanceMinor < 0 }

            WalletUiState(
                accounts = accounts,
                assets = assets,
                debts = debts,
                netAssetsMinor = accounts.sumOf { it.balanceMinor },
                negativeCount = negatives.size,
                debtTotalMinor = negatives.sumOf { -it.balanceMinor }
            )
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            WalletUiState()
        )
}
