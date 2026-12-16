package com.example.shouzhang.ui

import android.app.Application
import android.net.Uri
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.AndroidViewModel
import com.example.shouzhang.data.AutoBackupFrequency
import com.example.shouzhang.data.AutoBackupManager
import com.example.shouzhang.data.AutoBackupOutcome
import com.example.shouzhang.data.AutoBackupPrefs
import com.example.shouzhang.data.BackupSecretStore
import com.example.shouzhang.data.BackupStorage
import com.example.shouzhang.work.AutoBackupScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AutoBackupUiState(
    val enabled: Boolean = false,
    val frequency: AutoBackupFrequency = AutoBackupFrequency.DAILY,
    val folderUri: String? = null,
    val folderName: String? = null,
    val keepCount: Int = 7,
    val encrypted: Boolean = false,
    val lastSuccessAt: Long? = null,
    val lastSuccessFile: String? = null,
    val lastError: String? = null,
    val lastErrorAt: Long? = null,
    val notificationsEnabled: Boolean = false
)

class AutoBackupViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext
    private val _state = MutableStateFlow(loadState())
    val state: StateFlow<AutoBackupUiState> = _state.asStateFlow()

    fun refresh() {
        _state.value = loadState()
    }

    fun syncSchedule() {
        AutoBackupScheduler.sync(context)
    }

    fun setEnabled(enabled: Boolean): Boolean {
        if (enabled && AutoBackupPrefs.read(context).folderUri.isNullOrBlank()) return false
        AutoBackupPrefs.setEnabled(context, enabled)
        refresh()
        syncSchedule()
        return true
    }

    fun setFrequency(frequency: AutoBackupFrequency) {
        AutoBackupPrefs.setFrequency(context, frequency)
        refresh()
        syncSchedule()
    }

    fun setKeepCount(count: Int) {
        AutoBackupPrefs.setKeepCount(context, count)
        refresh()
    }

    fun setFolder(uriString: String) {
        AutoBackupPrefs.setFolderUri(context, uriString)
        refresh()
        syncSchedule()
    }

    fun setPassword(password: String): Result<Unit> = runCatching {
        BackupSecretStore.setPassword(context, password)
        refresh()
    }

    fun clearPassword(): Result<Unit> = runCatching {
        BackupSecretStore.clear(context)
        refresh()
    }

    suspend fun runNow(): Result<AutoBackupOutcome> {
        val result = AutoBackupManager.runBackup(context, notifyOnFailure = false)
        refresh()
        return result
    }

    private fun loadState(): AutoBackupUiState {
        val settings = AutoBackupPrefs.read(context)
        return AutoBackupUiState(
            enabled = settings.enabled,
            frequency = settings.frequency,
            folderUri = settings.folderUri,
            folderName = settings.folderUri?.let { uri ->
                runCatching { BackupStorage.folderName(context, Uri.parse(uri)) }.getOrNull()
            },
            keepCount = settings.keepCount,
            encrypted = BackupSecretStore.hasPassword(context),
            lastSuccessAt = settings.lastSuccessAt,
            lastSuccessFile = settings.lastSuccessFile,
            lastError = settings.lastError,
            lastErrorAt = settings.lastErrorAt,
            notificationsEnabled = NotificationManagerCompat.from(context)
                .areNotificationsEnabled()
        )
    }
}
