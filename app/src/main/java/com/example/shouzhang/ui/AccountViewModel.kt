package com.example.shouzhang.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shouzhang.data.LedgerRepository
import com.example.shouzhang.data.local.AccountEntity
import com.example.shouzhang.data.local.LedgerDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AccountViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LedgerRepository(LedgerDatabase.get(application))

    val accounts = repository.accounts.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    fun add(name: String, type: String, balanceMinor: Long, colorHex: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addAccount(name, type, balanceMinor, colorHex)
        }
    }

    fun update(item: AccountEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateAccount(item)
        }
    }

    fun archive(item: AccountEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.archiveAccount(item)
        }
    }
}
