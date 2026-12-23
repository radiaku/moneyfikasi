package dev.muffar.moneyfikasi.data.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.muffar.moneyfikasi.data.reminder.BillReminderRepositoryImpl
import dev.muffar.moneyfikasi.data.reminder.WorkManagerBillReminderScheduler
import dev.muffar.moneyfikasi.domain.reminder.BillReminderRepository
import dev.muffar.moneyfikasi.domain.reminder.BillReminderScheduler
import javax.inject.Singleton

/** The app module provides the notifier, because a notification opens its activity. */
@Module
@InstallIn(SingletonComponent::class)
object BillReminderModule {

    @Provides
    @Singleton
    fun provideBillReminderRepository(dataStore: DataStore<Preferences>): BillReminderRepository {
        return BillReminderRepositoryImpl(dataStore)
    }

    @Provides
    fun provideBillReminderScheduler(
        scheduler: WorkManagerBillReminderScheduler,
    ): BillReminderScheduler = scheduler
}
