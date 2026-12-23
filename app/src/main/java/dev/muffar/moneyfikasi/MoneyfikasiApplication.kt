package dev.muffar.moneyfikasi

import android.app.Application
import com.jakewharton.threetenabp.AndroidThreeTen
import dagger.hilt.android.HiltAndroidApp
import dev.muffar.moneyfikasi.data.recurring.RecurringTransactionScheduler
import dev.muffar.moneyfikasi.domain.reminder.BillReminderUseCases
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class MoneyfikasiApplication : Application() {

    @Inject
    lateinit var billReminderUseCases: BillReminderUseCases

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        AndroidThreeTen.init(this)
        RecurringTransactionScheduler.schedule(this)
        scope.launch { billReminderUseCases.resumeBillReminders() }
    }
}
