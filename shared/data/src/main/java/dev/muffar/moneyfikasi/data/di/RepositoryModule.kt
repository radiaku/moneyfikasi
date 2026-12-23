package dev.muffar.moneyfikasi.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.muffar.moneyfikasi.data.appearance.AppearanceRepositoryImpl
import dev.muffar.moneyfikasi.data.db.MoneyfikasiDatabase
import dev.muffar.moneyfikasi.data.category.CategoryDao
import dev.muffar.moneyfikasi.data.debt.DebtDao
import dev.muffar.moneyfikasi.data.recurring.RecurringTransactionDao
import dev.muffar.moneyfikasi.data.transaction.TransactionDao
import dev.muffar.moneyfikasi.data.transfer.TransferDao
import dev.muffar.moneyfikasi.data.transfer.TransferRepositoryImpl
import dev.muffar.moneyfikasi.data.wallet.WalletDao
import dev.muffar.moneyfikasi.data.preferences.PreferencesManager
import dev.muffar.moneyfikasi.data.backup.BackupRestoreRepositoryImpl
import dev.muffar.moneyfikasi.data.category.CategoryRepositoryImpl
import dev.muffar.moneyfikasi.data.debt.DebtRepositoryImpl
import dev.muffar.moneyfikasi.data.preferences.PreferencesRepositoryImpl
import dev.muffar.moneyfikasi.data.recurring.RecurringTransactionRepositoryImpl
import dev.muffar.moneyfikasi.data.transaction.TransactionRepositoryImpl
import dev.muffar.moneyfikasi.data.wallet.WalletRepositoryImpl
import dev.muffar.moneyfikasi.domain.appearance.AppearanceRepository
import dev.muffar.moneyfikasi.domain.backup.BackupRestoreRepository
import dev.muffar.moneyfikasi.domain.category.CategoryRepository
import dev.muffar.moneyfikasi.domain.debt.DebtRepository
import dev.muffar.moneyfikasi.domain.preferences.PreferencesRepository
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionRepository
import dev.muffar.moneyfikasi.domain.transaction.TransactionRepository
import dev.muffar.moneyfikasi.domain.transfer.TransferRepository
import dev.muffar.moneyfikasi.domain.wallet.WalletRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideCategoryRepository(categoryDao: CategoryDao): CategoryRepository {
        return CategoryRepositoryImpl(categoryDao)
    }

    @Provides
    @Singleton
    fun provideWalletRepository(walletDao: WalletDao): WalletRepository {
        return WalletRepositoryImpl(walletDao)
    }

    @Provides
    @Singleton
    fun provideTransactionRepository(transactionDao: TransactionDao): TransactionRepository {
        return TransactionRepositoryImpl(transactionDao)
    }

    @Provides
    @Singleton
    fun provideRecurringTransactionRepository(
        recurringTransactionDao: RecurringTransactionDao,
    ): RecurringTransactionRepository {
        return RecurringTransactionRepositoryImpl(recurringTransactionDao)
    }

    @Provides
    @Singleton
    fun provideTransferRepository(transferDao: TransferDao): TransferRepository {
        return TransferRepositoryImpl(transferDao)
    }

    @Provides
    @Singleton
    fun provideDebtRepository(debtDao: DebtDao): DebtRepository {
        return DebtRepositoryImpl(debtDao)
    }

    @Provides
    @Singleton
    fun provideBackupRestoreRepository(
        @ApplicationContext context: Context,
        db: MoneyfikasiDatabase,
    ): BackupRestoreRepository {
        return BackupRestoreRepositoryImpl(context, db)
    }

    @Provides
    @Singleton
    fun provideAppearanceRepository(dataStore: DataStore<Preferences>): AppearanceRepository {
        return AppearanceRepositoryImpl(dataStore)
    }

    @Provides
    @Singleton
    fun providePreferencesRepository(
        preferencesManager: PreferencesManager,
    ): PreferencesRepository {
        return PreferencesRepositoryImpl(preferencesManager)
    }
}