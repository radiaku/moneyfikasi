package dev.muffar.moneyfikasi.reminder

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.muffar.moneyfikasi.domain.reminder.BillNotifier

@Module
@InstallIn(SingletonComponent::class)
object BillNotifierModule {

    @Provides
    fun provideBillNotifier(notifier: AndroidBillNotifier): BillNotifier = notifier
}
