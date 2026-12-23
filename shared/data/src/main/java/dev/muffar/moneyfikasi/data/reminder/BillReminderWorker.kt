package dev.muffar.moneyfikasi.data.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionUseCases
import dev.muffar.moneyfikasi.domain.reminder.BillReminderUseCases
import kotlinx.coroutines.flow.first
import org.threeten.bp.LocalDate
import kotlin.coroutines.cancellation.CancellationException

/**
 * Sends the bill reminders and queues itself for the next day. Don't rename or move this class:
 * WorkManager stores its full name for jobs that are already queued.
 */
class BillReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface BillReminderEntryPoint {
        fun recurringTransactionUseCases(): RecurringTransactionUseCases
        fun billReminderUseCases(): BillReminderUseCases
        fun billReminderScheduler(): WorkManagerBillReminderScheduler
    }

    override suspend fun doWork(): Result {
        return try {
            val entryPoint = EntryPointAccessors
                .fromApplication(applicationContext, BillReminderEntryPoint::class.java)
            val reminders = entryPoint.billReminderUseCases()
            val today = LocalDate.now()

            // Bills are compared with the wallet's balance, so payments that are due go first.
            entryPoint.recurringTransactionUseCases().addDueRecurringTransactions(today)
            reminders.sendBillReminders(today)

            val settings = reminders.getBillReminderSettings().first()
            if (settings.isEnabled) entryPoint.billReminderScheduler().queueNext(settings.time)
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
