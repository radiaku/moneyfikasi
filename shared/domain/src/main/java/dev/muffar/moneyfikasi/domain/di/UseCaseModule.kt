package dev.muffar.moneyfikasi.domain.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.muffar.moneyfikasi.domain.appearance.AppearanceRepository
import dev.muffar.moneyfikasi.domain.appearance.AppearanceUseCases
import dev.muffar.moneyfikasi.domain.appearance.GetThemeMode
import dev.muffar.moneyfikasi.domain.appearance.SetThemeMode
import dev.muffar.moneyfikasi.domain.backup.BackupRestoreRepository
import dev.muffar.moneyfikasi.domain.category.CategoryRepository
import dev.muffar.moneyfikasi.domain.preferences.PreferencesRepository
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionRepository
import dev.muffar.moneyfikasi.domain.transaction.TransactionRepository
import dev.muffar.moneyfikasi.domain.wallet.WalletRepository
import dev.muffar.moneyfikasi.domain.backup.BackupData
import dev.muffar.moneyfikasi.domain.backup.BackupRestoreUseCases
import dev.muffar.moneyfikasi.domain.backup.RestoreData
import dev.muffar.moneyfikasi.domain.category.CategoryUseCases
import dev.muffar.moneyfikasi.domain.category.DeleteAllCategories
import dev.muffar.moneyfikasi.domain.category.DeleteCategory
import dev.muffar.moneyfikasi.domain.category.GetAllCategories
import dev.muffar.moneyfikasi.domain.category.GetCategoryById
import dev.muffar.moneyfikasi.domain.category.SaveAllCategories
import dev.muffar.moneyfikasi.domain.category.SaveCategory
import dev.muffar.moneyfikasi.domain.category.UpdateCategory
import dev.muffar.moneyfikasi.domain.debt.DebtRepository
import dev.muffar.moneyfikasi.domain.debt.DebtUseCases
import dev.muffar.moneyfikasi.domain.debt.DeleteDebt
import dev.muffar.moneyfikasi.domain.debt.DeleteDebtPayment
import dev.muffar.moneyfikasi.domain.debt.GetDebt
import dev.muffar.moneyfikasi.domain.debt.GetDebtMovements
import dev.muffar.moneyfikasi.domain.debt.GetDebts
import dev.muffar.moneyfikasi.domain.debt.SaveDebt
import dev.muffar.moneyfikasi.domain.debt.SaveDebtPayment
import dev.muffar.moneyfikasi.domain.preferences.IsBalanceVisible
import dev.muffar.moneyfikasi.domain.preferences.PreferencesUseCases
import dev.muffar.moneyfikasi.domain.preferences.SetBalanceVisibility
import dev.muffar.moneyfikasi.domain.recurring.AddDueRecurringTransactions
import dev.muffar.moneyfikasi.domain.recurring.DeleteRecurringTransaction
import dev.muffar.moneyfikasi.domain.recurring.GetRecurringTransactionById
import dev.muffar.moneyfikasi.domain.recurring.GetRecurringTransactions
import dev.muffar.moneyfikasi.domain.recurring.GetScheduledPayments
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionUseCases
import dev.muffar.moneyfikasi.domain.recurring.RecordScheduledPayment
import dev.muffar.moneyfikasi.domain.recurring.SaveRecurringTransaction
import dev.muffar.moneyfikasi.domain.recurring.SetRecurringTransactionActive
import dev.muffar.moneyfikasi.domain.reminder.BillNotifier
import dev.muffar.moneyfikasi.domain.reminder.BillReminderRepository
import dev.muffar.moneyfikasi.domain.reminder.BillReminderScheduler
import dev.muffar.moneyfikasi.domain.reminder.BillReminderUseCases
import dev.muffar.moneyfikasi.domain.reminder.GetBillReminderSettings
import dev.muffar.moneyfikasi.domain.reminder.GetBillReminders
import dev.muffar.moneyfikasi.domain.reminder.ResumeBillReminders
import dev.muffar.moneyfikasi.domain.reminder.SaveBillReminderSettings
import dev.muffar.moneyfikasi.domain.reminder.SendBillReminders
import dev.muffar.moneyfikasi.domain.spending.GetSpendingHistory
import dev.muffar.moneyfikasi.domain.spending.SpendingUseCases
import dev.muffar.moneyfikasi.domain.transaction.DeleteAllTransactions
import dev.muffar.moneyfikasi.domain.transaction.DeleteTransaction
import dev.muffar.moneyfikasi.domain.transaction.GetAllTransactions
import dev.muffar.moneyfikasi.domain.transaction.GetTransactionById
import dev.muffar.moneyfikasi.domain.transaction.GetTransactions
import dev.muffar.moneyfikasi.domain.transaction.SaveAllTransactions
import dev.muffar.moneyfikasi.domain.transaction.SaveTransaction
import dev.muffar.moneyfikasi.domain.transaction.SaveTransactionImage
import dev.muffar.moneyfikasi.domain.transaction.TransactionUseCases
import dev.muffar.moneyfikasi.domain.transfer.DeleteTransfer
import dev.muffar.moneyfikasi.domain.transfer.GetTransferById
import dev.muffar.moneyfikasi.domain.transfer.GetTransfers
import dev.muffar.moneyfikasi.domain.transfer.SaveTransfer
import dev.muffar.moneyfikasi.domain.transfer.TransferRepository
import dev.muffar.moneyfikasi.domain.transfer.TransferUseCases
import dev.muffar.moneyfikasi.domain.wallet.DeleteAllWallets
import dev.muffar.moneyfikasi.domain.wallet.DeleteWallet
import dev.muffar.moneyfikasi.domain.wallet.GetAllWallets
import dev.muffar.moneyfikasi.domain.wallet.GetWalletById
import dev.muffar.moneyfikasi.domain.wallet.SaveAllWallets
import dev.muffar.moneyfikasi.domain.wallet.SaveWallet
import dev.muffar.moneyfikasi.domain.wallet.UpdateWallet
import dev.muffar.moneyfikasi.domain.wallet.WalletUseCases

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    fun provideCategoryUseCases(
        categoryRepository: CategoryRepository,
    ) = CategoryUseCases(
        saveCategory = SaveCategory(categoryRepository),
        saveAllCategories = SaveAllCategories(categoryRepository),
        updateCategory = UpdateCategory(categoryRepository),
        deleteCategory = DeleteCategory(categoryRepository),
        deleteAllCategories = DeleteAllCategories(categoryRepository),
        getAllCategories = GetAllCategories(categoryRepository),
        getCategoryById = GetCategoryById(categoryRepository),
    )

    @Provides
    fun provideWalletUseCases(
        walletRepository: WalletRepository,
    ) = WalletUseCases(
        saveWallet = SaveWallet(walletRepository),
        saveAllWallets = SaveAllWallets(walletRepository),
        updateWallet = UpdateWallet(walletRepository),
        deleteWallet = DeleteWallet(walletRepository),
        deleteAllWallets = DeleteAllWallets(walletRepository),
        getAllWallets = GetAllWallets(walletRepository),
        getWalletById = GetWalletById(walletRepository),
    )

    @Provides
    fun provideTransactionUseCases(
        transactionRepository: TransactionRepository,
    ) = TransactionUseCases(
        saveTransaction = SaveTransaction(transactionRepository),
        saveAllTransactions = SaveAllTransactions(transactionRepository),
        deleteTransaction = DeleteTransaction(transactionRepository),
        deleteAllTransactions = DeleteAllTransactions(transactionRepository),
        getTransactionById = GetTransactionById(transactionRepository),
        getAllTransactions = GetAllTransactions(transactionRepository),
        getTransactions = GetTransactions(transactionRepository),
        saveTransactionImage = SaveTransactionImage()
    )

    @Provides
    fun provideSpendingUseCases(
        transactionRepository: TransactionRepository,
    ) = SpendingUseCases(
        getSpendingHistory = GetSpendingHistory(transactionRepository),
    )

    @Provides
    fun provideRecurringTransactionUseCases(
        recurringTransactionRepository: RecurringTransactionRepository,
    ) = RecurringTransactionUseCases(
        getRecurringTransactions = GetRecurringTransactions(recurringTransactionRepository),
        getRecurringTransactionById = GetRecurringTransactionById(recurringTransactionRepository),
        saveRecurringTransaction = SaveRecurringTransaction(recurringTransactionRepository),
        deleteRecurringTransaction = DeleteRecurringTransaction(recurringTransactionRepository),
        setRecurringTransactionActive = SetRecurringTransactionActive(recurringTransactionRepository),
        getScheduledPayments = GetScheduledPayments(recurringTransactionRepository),
        addDueRecurringTransactions = AddDueRecurringTransactions(recurringTransactionRepository),
        recordScheduledPayment = RecordScheduledPayment(recurringTransactionRepository),
    )

    @Provides
    fun provideBillReminderUseCases(
        recurringTransactionRepository: RecurringTransactionRepository,
        billReminderRepository: BillReminderRepository,
        billReminderScheduler: BillReminderScheduler,
        billNotifier: BillNotifier,
    ) = BillReminderUseCases(
        getBillReminderSettings = GetBillReminderSettings(billReminderRepository),
        saveBillReminderSettings = SaveBillReminderSettings(
            billReminderRepository,
            billReminderScheduler
        ),
        resumeBillReminders = ResumeBillReminders(billReminderRepository, billReminderScheduler),
        sendBillReminders = SendBillReminders(
            GetBillReminders(recurringTransactionRepository),
            billReminderRepository,
            billNotifier
        ),
    )

    @Provides
    fun provideTransferUseCases(
        transferRepository: TransferRepository,
    ) = TransferUseCases(
        getTransfers = GetTransfers(transferRepository),
        getTransferById = GetTransferById(transferRepository),
        saveTransfer = SaveTransfer(transferRepository),
        deleteTransfer = DeleteTransfer(transferRepository),
    )

    @Provides
    fun provideDebtUseCases(
        debtRepository: DebtRepository,
    ) = DebtUseCases(
        getDebts = GetDebts(debtRepository),
        getDebt = GetDebt(debtRepository),
        getDebtMovements = GetDebtMovements(debtRepository),
        saveDebt = SaveDebt(debtRepository),
        deleteDebt = DeleteDebt(debtRepository),
        saveDebtPayment = SaveDebtPayment(debtRepository),
        deleteDebtPayment = DeleteDebtPayment(debtRepository),
    )

    @Provides
    fun provideBackupRestoreUseCases(
        backupRestoreRepository: BackupRestoreRepository,
    ) = BackupRestoreUseCases(
        backupData = BackupData(backupRestoreRepository),
        restoreData = RestoreData(backupRestoreRepository),
    )

    @Provides
    fun provideAppearanceUseCases(
        appearanceRepository: AppearanceRepository,
    ) = AppearanceUseCases(
        getThemeMode = GetThemeMode(appearanceRepository),
        setThemeMode = SetThemeMode(appearanceRepository),
    )

    @Provides
    fun providePreferencesUseCases(
        preferencesRepository: PreferencesRepository,
    ) = PreferencesUseCases(
        setBalanceVisibility = SetBalanceVisibility(preferencesRepository),
        isBalanceVisible = IsBalanceVisible(preferencesRepository),
    )
}