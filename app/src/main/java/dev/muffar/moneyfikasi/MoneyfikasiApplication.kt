package dev.muffar.moneyfikasi

import android.app.Application
import com.jakewharton.threetenabp.AndroidThreeTen
import dagger.hilt.android.HiltAndroidApp
import dev.muffar.moneyfikasi.data.recurring.RecurringTransactionScheduler

@HiltAndroidApp
class MoneyfikasiApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidThreeTen.init(this)
        RecurringTransactionScheduler.schedule(this)
    }
}