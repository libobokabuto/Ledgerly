package com.example.shouzhang.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.shouzhang.data.AutoBackupManager
import com.example.shouzhang.data.AutoBackupPrefs
import java.util.concurrent.TimeUnit

class AutoBackupWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        if (!AutoBackupPrefs.read(applicationContext).enabled) return Result.success()
        AutoBackupManager.runBackup(applicationContext, notifyOnFailure = true)
        // 周期任务不因单次失败停止；失败原因已记录并尝试通知，下一周期继续。
        return Result.success()
    }
}

object AutoBackupScheduler {
    private const val WORK_NAME = "auto_backup_periodic"

    fun sync(context: Context) {
        val settings = AutoBackupPrefs.read(context)
        val workManager = WorkManager.getInstance(context)
        if (!settings.enabled || settings.folderUri.isNullOrBlank()) {
            workManager.cancelUniqueWork(WORK_NAME)
            return
        }
        val request = PeriodicWorkRequestBuilder<AutoBackupWorker>(
            settings.frequency.days.toLong(),
            TimeUnit.DAYS
        )
            .setInitialDelay(15, TimeUnit.MINUTES)
            .build()
        workManager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}
