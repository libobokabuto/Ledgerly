package com.example.shouzhang.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shouzhang.data.LedgerRepository
import com.example.shouzhang.data.local.CategoryEntity
import com.example.shouzhang.data.local.LedgerDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CategoryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LedgerRepository(LedgerDatabase.get(application))

    val categories = repository.categories.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    fun add(name: String, type: String, colorHex: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addCategory(name, type, colorHex)
        }
    }

    fun update(item: CategoryEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateCategory(item)
        }
    }

    fun delete(item: CategoryEntity, onResult: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val deleted = repository.deleteCategory(item)
            withContext(Dispatchers.Main) { onResult(deleted) }
        }
    }
}
