package com.example.shouzhang.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.shouzhang.data.BackupData
import com.example.shouzhang.data.BackupCrypto
import com.example.shouzhang.data.LedgerRepository
import com.example.shouzhang.data.local.LedgerDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BackupViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LedgerRepository(LedgerDatabase.get(application))

    suspend fun exportJson(): String = withContext(Dispatchers.IO) {
        repository.exportBackupJson()
    }

    suspend fun isEncrypted(text: String): Boolean = withContext(Dispatchers.IO) {
        BackupCrypto.isEncrypted(text)
    }

    suspend fun preview(text: String, password: String? = null): BackupData =
        withContext(Dispatchers.IO) {
            repository.decodeBackup(text, password)
        }

    suspend fun restore(text: String, password: String? = null): BackupData =
        withContext(Dispatchers.IO) {
            repository.restoreBackup(text, password)
        }
}
