package com.example.shouzhang.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.shouzhang.MainActivity
import com.example.shouzhang.R
import com.example.shouzhang.data.local.LedgerDatabase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class AutoBackupOutcome(
    val fileName: String,
    val encrypted: Boolean,
    val folderName: String,
    val deletedOldCount: Int,
    val bytes: Int
)

/**
 * 本地自动备份：完整 JSON 写入用户通过 SAF 选择的文件夹，按设置保留最近 N 份。
 * 设置了备份密码时整份 JSON 用 AES-GCM 加密；失败会记录状态并按通知权限提示。
 */
object AutoBackupManager {
    private const val CHANNEL_ID = "auto_backup"
    private const val NOTIFICATION_ID = 2002
    private val fileNameFormat = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS")

    suspend fun runBackup(
        context: Context,
        notifyOnFailure: Boolean = false
    ): Result<AutoBackupOutcome> = withContext(Dispatchers.IO) {
        val attemptAt = System.currentTimeMillis()
        try {
            val settings = AutoBackupPrefs.read(context)
            val folderUri = settings.folderUri
                ?: throw BackupException("还没有选择备份文件夹")
            val treeUri = Uri.parse(folderUri)
            if (!BackupStorage.hasPersistedWriteAccess(context, treeUri)) {
                throw BackupException("备份文件夹权限已失效，请重新选择文件夹")
            }

            val password = BackupSecretStore.getPassword(context)
            val json = LedgerRepository(LedgerDatabase.get(context)).exportBackupJson()
            val encrypted = password != null
            val content = if (password != null) {
                BackupCrypto.encrypt(json, password)
            } else {
                json
            }
            val at = System.currentTimeMillis()
            val fileName = BackupStorage.AUTO_PREFIX +
                fileNameFormat.format(
                    Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault())
                ) + ".json"
            BackupStorage.writeText(context, treeUri, fileName, content)

            val existing = BackupStorage.listAutoBackups(context, treeUri)
                .sortedByDescending { it.name }
            var deleted = 0
            existing.drop(settings.keepCount).forEach { old ->
                if (runCatching { BackupStorage.delete(context, treeUri, old) }.isSuccess) {
                    deleted++
                }
            }
            AutoBackupPrefs.recordSuccess(context, at, fileName)
            Result.success(
                AutoBackupOutcome(
                    fileName = fileName,
                    encrypted = encrypted,
                    folderName = BackupStorage.folderName(context, treeUri) ?: "备份文件夹",
                    deletedOldCount = deleted,
                    bytes = content.toByteArray(Charsets.UTF_8).size
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val message = e.message?.takeIf { it.isNotBlank() } ?: "未知错误"
            AutoBackupPrefs.recordFailure(context, attemptAt, message)
            if (notifyOnFailure) notifyFailure(context, message)
            Result.failure(BackupException(message))
        }
    }

    private fun notifyFailure(context: Context, message: String) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "自动备份",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "本地自动备份失败提醒"
                }
                context.getSystemService(NotificationManager::class.java)
                    .createNotificationChannel(channel)
            }
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                2,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("自动备份失败")
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()
            manager.notify(NOTIFICATION_ID, notification)
        }
    }
}
