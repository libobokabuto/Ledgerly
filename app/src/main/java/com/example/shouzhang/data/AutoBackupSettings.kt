package com.example.shouzhang.data

import android.content.Context

enum class AutoBackupFrequency(val days: Int) {
    DAILY(1),
    WEEKLY(7)
}

data class AutoBackupSettings(
    val enabled: Boolean = false,
    val frequency: AutoBackupFrequency = AutoBackupFrequency.DAILY,
    val folderUri: String? = null,
    val keepCount: Int = 7,
    val lastAttemptAt: Long? = null,
    val lastSuccessAt: Long? = null,
    val lastSuccessFile: String? = null,
    val lastError: String? = null,
    val lastErrorAt: Long? = null
)

/**
 * 自动备份的非敏感设置。备份密码不在这里，见 BackupSecretStore（Android Keystore）。
 */
object AutoBackupPrefs {
    private const val PREFS = "shouzhang_auto_backup"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_FREQUENCY = "frequency"
    private const val KEY_FOLDER_URI = "folder_uri"
    private const val KEY_KEEP_COUNT = "keep_count"
    private const val KEY_LAST_ATTEMPT_AT = "last_attempt_at"
    private const val KEY_LAST_SUCCESS_AT = "last_success_at"
    private const val KEY_LAST_SUCCESS_FILE = "last_success_file"
    private const val KEY_LAST_ERROR = "last_error"
    private const val KEY_LAST_ERROR_AT = "last_error_at"

    fun read(context: Context): AutoBackupSettings {
        val prefs = prefs(context)
        val frequency = runCatching {
            AutoBackupFrequency.valueOf(prefs.getString(KEY_FREQUENCY, null).orEmpty())
        }.getOrDefault(AutoBackupFrequency.DAILY)
        return AutoBackupSettings(
            enabled = prefs.getBoolean(KEY_ENABLED, false),
            frequency = frequency,
            folderUri = prefs.getString(KEY_FOLDER_URI, null)?.takeIf { it.isNotBlank() },
            keepCount = prefs.getInt(KEY_KEEP_COUNT, 7).coerceIn(2, 30),
            lastAttemptAt = prefs.getLongOrNull(KEY_LAST_ATTEMPT_AT),
            lastSuccessAt = prefs.getLongOrNull(KEY_LAST_SUCCESS_AT),
            lastSuccessFile = prefs.getString(KEY_LAST_SUCCESS_FILE, null),
            lastError = prefs.getString(KEY_LAST_ERROR, null)?.takeIf { it.isNotBlank() },
            lastErrorAt = prefs.getLongOrNull(KEY_LAST_ERROR_AT)
        )
    }

    fun setEnabled(context: Context, value: Boolean) {
        edit(context) { putBoolean(KEY_ENABLED, value) }
    }

    fun setFrequency(context: Context, value: AutoBackupFrequency) {
        edit(context) { putString(KEY_FREQUENCY, value.name) }
    }

    fun setFolderUri(context: Context, value: String?) {
        edit(context) {
            if (value.isNullOrBlank()) remove(KEY_FOLDER_URI) else putString(KEY_FOLDER_URI, value)
        }
    }

    fun setKeepCount(context: Context, value: Int) {
        edit(context) { putInt(KEY_KEEP_COUNT, value.coerceIn(2, 30)) }
    }

    fun recordSuccess(context: Context, at: Long, fileName: String) {
        edit(context) {
            putLong(KEY_LAST_ATTEMPT_AT, at)
            putLong(KEY_LAST_SUCCESS_AT, at)
            putString(KEY_LAST_SUCCESS_FILE, fileName)
            remove(KEY_LAST_ERROR)
            remove(KEY_LAST_ERROR_AT)
        }
    }

    fun recordFailure(context: Context, at: Long, message: String) {
        edit(context) {
            putLong(KEY_LAST_ATTEMPT_AT, at)
            putString(KEY_LAST_ERROR, message.take(300))
            putLong(KEY_LAST_ERROR_AT, at)
        }
    }

    private fun edit(context: Context, block: android.content.SharedPreferences.Editor.() -> Unit) {
        prefs(context).edit().apply(block).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun android.content.SharedPreferences.getLongOrNull(key: String): Long? =
        if (contains(key)) getLong(key, 0L) else null
}
