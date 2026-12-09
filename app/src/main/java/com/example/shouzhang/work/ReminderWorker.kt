package com.example.shouzhang.work

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.room.withTransaction
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.shouzhang.MainActivity
import com.example.shouzhang.R
import com.example.shouzhang.data.local.LedgerDatabase
import com.example.shouzhang.data.local.SubscriptionEntity
import com.example.shouzhang.data.local.TransactionEntity
import com.example.shouzhang.ui.formatMoney
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    @SuppressLint("MissingPermission")
    override suspend fun doWork(): Result {
        val context = applicationContext
        val db = LedgerDatabase.get(context)
        val subscriptions = runCatching {
            db.subscriptionDao().getAllActive()
        }.getOrElse { return Result.success() }

        val zone = ZoneId.systemDefault()
        val today = LocalDate.now()
        val tomorrow = today.plusDays(1)
        val todayDue = subscriptions.filter {
            LocalDate.ofEpochDay(it.nextDueEpochDay) == today
        }
        val tomorrowDue = subscriptions.filter {
            LocalDate.ofEpochDay(it.nextDueEpochDay) == tomorrow
        }
        val due = todayDue + tomorrowDue
        if (due.isEmpty()) return Result.success()

        val autoPosted = mutableListOf<SubscriptionEntity>()
        if (todayDue.isNotEmpty()) {
            val dayStart = today.atStartOfDay(zone).toInstant().toEpochMilli()
            val dayEnd = tomorrow.atStartOfDay(zone).toInstant().toEpochMilli()
            todayDue.forEach { subscription ->
                val existing = db.transactionDao().countMatching(
                    subscription.name,
                    subscription.amountMinor,
                    dayStart,
                    dayEnd
                )
                db.withTransaction {
                    if (existing == 0) {
                        db.transactionDao().insert(
                            TransactionEntity(
                                type = "EXPENSE",
                                amountMinor = subscription.amountMinor,
                                accountId = subscription.accountId,
                                categoryId = subscription.categoryId,
                                note = subscription.name,
                                occurredAt = System.currentTimeMillis()
                            )
                        )
                        db.accountDao().adjustBalance(
                            subscription.accountId,
                            -subscription.amountMinor
                        )
                        autoPosted += subscription
                    }
                    db.subscriptionDao().update(
                        subscription.copy(
                            nextDueEpochDay = nextDue(
                                LocalDate.ofEpochDay(subscription.nextDueEpochDay),
                                subscription.cycle
                            ).toEpochDay()
                        )
                    )
                }
            }
        }

        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return Result.success()
        }

        ensureChannel(context)
        val title = when {
            autoPosted.isNotEmpty() -> "已自动记 ${autoPosted.size} 笔周期账单"
            todayDue.isNotEmpty() -> "今天有 ${todayDue.size} 笔账单"
            else -> "明天有 ${tomorrowDue.size} 笔账单"
        }
        val body = due.joinToString("、") {
            "${it.name} ${formatMoney(it.amountMinor)}"
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
        return Result.success()
    }

    private fun nextDue(date: LocalDate, cycle: String): LocalDate = when (cycle) {
        "YEARLY" -> date.plusYears(1)
        "WEEKLY" -> date.plusWeeks(1)
        else -> date.plusMonths(1)
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "账单提醒",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "周期账单到期提醒"
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "bill_reminders"
        private const val NOTIFICATION_ID = 1001
    }
}

object ReminderScheduler {
    private const val WORK_NAME = "bill_reminders_daily"

    fun schedule(context: Context) {
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(9, 0)
        if (!next.isAfter(now)) {
            next = next.plusDays(1)
        }
        val initialDelay = Duration.between(now, next).toMillis().coerceAtLeast(0L)

        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
