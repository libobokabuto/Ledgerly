package com.example.shouzhang.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shouzhang.data.LedgerRepository
import com.example.shouzhang.data.local.LedgerDatabase
import com.example.shouzhang.data.local.TransferEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TransferViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LedgerRepository(LedgerDatabase.get(application))

    val accounts = repository.accounts.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val transfers = repository.allTransfers.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    fun add(fromAccountId: Long, toAccountId: Long, amountMinor: Long, note: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addTransfer(fromAccountId, toAccountId, amountMinor, note)
        }
    }

    fun delete(item: TransferEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTransfer(item)
        }
    }
}
