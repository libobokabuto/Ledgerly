package com.example.shouzhang.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shouzhang.data.LedgerRepository
import com.example.shouzhang.data.local.LedgerDatabase
import com.example.shouzhang.data.local.TransactionWithDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class TransactionsUiState(
    val query: String = "",
    val transactions: List<TransactionWithDetails> = emptyList()
)

class TransactionsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LedgerRepository(LedgerDatabase.get(application))
    private val query = MutableStateFlow("")

    val uiState = combine(
        repository.observeAllDetails(),
        query
    ) { items, text ->
        val keyword = text.trim()
        val filtered = if (keyword.isEmpty()) {
            items
        } else {
            items.filter { item ->
                item.transaction.note.contains(keyword, ignoreCase = true) ||
                    item.categoryName.orEmpty().contains(keyword, ignoreCase = true) ||
                    item.accountName.orEmpty().contains(keyword, ignoreCase = true)
            }
        }
        TransactionsUiState(query = text, transactions = filtered)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        TransactionsUiState()
    )

    fun setQuery(value: String) {
        query.value = value
    }
}
