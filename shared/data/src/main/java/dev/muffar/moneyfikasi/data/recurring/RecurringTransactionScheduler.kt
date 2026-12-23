package dev.muffar.moneyfikasi.data.recurring

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object RecurringTransactionScheduler {

    // WorkManager stores each job's fully qualified worker class name. These jobs were queued
    // under the old class name (data.worker.RecurringTransactionWorker), which no longer exists.
    // With KEEP they would block the new jobs forever, so cancel them on every schedule call.
    private const val LEGACY_DAILY_WORK_NAME = "recurring_transactions_daily"
    private const val LEGACY_STARTUP_WORK_NAME = "recurring_transactions_startup"

    private const val DAILY_WORK_NAME = "recurring_transactions_daily_v2"
    private const val STARTUP_WORK_NAME = "recurring_transactions_startup_v2"

    fun schedule(context: Context) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(LEGACY_DAILY_WORK_NAME)
        workManager.cancelUniqueWork(LEGACY_STARTUP_WORK_NAME)
        workManager.enqueueUniquePeriodicWork(
            DAILY_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<RecurringTransactionWorker>(1, TimeUnit.DAYS).build()
        )
        workManager.enqueueUniqueWork(
            STARTUP_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<RecurringTransactionWorker>().build()
        )
    }
}
