package com.example.submanager.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.submanager.data.db.AppDatabase
import com.example.submanager.domain.EndDateCalculator
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class ExpiryCheckWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.getInstance(applicationContext)
        val activeSubscriptions = db.subscriptionDao().getAllActiveWithNotifications()
        val currentDate = LocalDate.now()

        for (sub in activeSubscriptions) {
            val endDate = EndDateCalculator.calculateEndDate(
                sub.start_date,
                sub.duration_value,
                sub.duration_unit
            )
            val daysRemaining = EndDateCalculator.daysRemaining(endDate, currentDate)
            val formattedDate = endDate.format(DateTimeFormatter.ISO_LOCAL_DATE)

            val (title, message) = when (daysRemaining) {
                0L -> "Subscription Expiring" to "${sub.name} expires today!"
                1L -> "Subscription Expiring Soon" to "${sub.name} will expire tomorrow (on $formattedDate)."
                in 2L..3L -> "Subscription Expiry Warning" to "${sub.name} will expire in $daysRemaining days (on $formattedDate)."
                else -> null
            } ?: continue

            NotificationHelper.showNotification(
                context = applicationContext,
                notificationId = sub.id.toInt(),
                title = title,
                message = message
            )
        }

        return Result.success()
    }
}
