package com.example.shouzhang.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shouzhang.data.LedgerRepository
import com.example.shouzhang.data.local.LedgerDatabase
import com.example.shouzhang.data.local.SubscriptionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SubscriptionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LedgerRepository(LedgerDatabase.get(application))

    val subscriptions = repository.allSubscriptions.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val accounts = repository.accounts.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val categories = repository.categories.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    fun add(
        name: String,
        amountMinor: Long,
        cycle: String,
        nextDueEpochDay: Long,
        accountId: Long,
        categoryId: Long
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addSubscription(
                name,
                amountMinor,
                cycle,
                nextDueEpochDay,
                accountId,
                categoryId
            )
        }
    }

    fun update(item: SubscriptionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateSubscription(item)
        }
    }

    fun delete(item: SubscriptionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSubscription(item)
        }
    }
}
