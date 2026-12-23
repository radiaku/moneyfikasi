package dev.muffar.moneyfikasi.data.reminder

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.muffar.moneyfikasi.domain.reminder.BillReminderScheduler
import org.threeten.bp.Duration
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * One job at a time, and each one queues the next. A daily periodic job would slowly drift away
 * from the chosen time, because it counts from the last run.
 */
class WorkManagerBillReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) : BillReminderScheduler {

    private val workManager get() = WorkManager.getInstance(context)

    override fun restart(time: LocalTime) =
        enqueue(delayBeforeFirstRun(LocalDateTime.now(), time), ExistingWorkPolicy.REPLACE)

    override fun ensureStarted(time: LocalTime) =
        enqueue(delayBeforeFirstRun(LocalDateTime.now(), time), ExistingWorkPolicy.KEEP)

    /** For the running job: replacing would cancel it, so the next one goes behind it. */
    fun queueNext(time: LocalTime) = enqueue(
        delayBeforeNextRun(LocalDateTime.now(), time),
        ExistingWorkPolicy.APPEND_OR_REPLACE
    )

    override fun stop() {
        workManager.cancelUniqueWork(WORK_NAME)
    }

    private fun enqueue(delay: Duration, policy: ExistingWorkPolicy) {
        workManager.enqueueUniqueWork(
            WORK_NAME,
            policy,
            OneTimeWorkRequestBuilder<BillReminderWorker>()
                .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
                .build()
        )
    }

    private companion object {
        const val WORK_NAME = "bill_reminders"
    }
}
