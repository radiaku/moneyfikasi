package dev.muffar.moneyfikasi.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import dev.muffar.moneyfikasi.domain.usecase.recurring.RecurringTransactionUseCases
import org.threeten.bp.LocalDate
import kotlin.coroutines.cancellation.CancellationException

/** Adds the recurring payments that are due. Safe to run more than once. */
class RecurringTransactionWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WorkerEntryPoint {
        fun recurringTransactionUseCases(): RecurringTransactionUseCases
    }

    override suspend fun doWork(): Result {
        return try {
            val useCases = EntryPointAccessors
                .fromApplication(applicationContext, WorkerEntryPoint::class.java)
                .recurringTransactionUseCases()
            useCases.addDueRecurringTransactions(LocalDate.now())
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
