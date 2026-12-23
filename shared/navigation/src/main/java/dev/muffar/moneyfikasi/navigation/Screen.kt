package dev.muffar.moneyfikasi.navigation

import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import java.util.UUID

sealed class Screen(val route: String) {
    data object Main : Screen("main")

    data object Search : Screen("search")
    data object Settings : Screen("settings")

    data object Categories : Screen("categories")
    data object AddEditCategory : Screen("add_edit_category/{type}?category_id={category_id}") {
        const val TYPE = "type"
        const val CATEGORY_ID = "category_id"
        fun routeWithArg(type: CategoryType, id: UUID? = null): String {
            val categoryId = id?.toString() ?: ""
            return "add_edit_category/$type?$CATEGORY_ID=$categoryId"
        }
    }

    data object Wallets : Screen("wallets")
    data object AddEditWallet : Screen("add_edit_wallet?wallet_id={wallet_id}") {
        const val TYPE = "type"
        const val WALLET_ID = "wallet_id"
        fun routeWithArg(id: UUID? = null): String {
            val walletId = id?.toString() ?: ""
            return "add_edit_wallet?$WALLET_ID=$walletId"
        }
    }

    data object RecurringTransactions : Screen("recurring_transactions")
    data object AddEditRecurringTransaction :
        Screen("add_edit_recurring_transaction?recurring_id={recurring_id}") {
        const val RECURRING_ID = "recurring_id"
        fun routeWithArg(id: UUID? = null): String {
            val recurringId = id?.toString() ?: ""
            return "add_edit_recurring_transaction?$RECURRING_ID=$recurringId"
        }
    }

    data object BillReminders : Screen("bill_reminders")

    data object Debts : Screen("debts")
    data object DebtDetail : Screen("debt_detail/{debt_id}") {
        const val DEBT_ID = "debt_id"
        fun routeWithArg(id: UUID): String {
            return "debt_detail/$id"
        }
    }

    data object AddEditDebt : Screen("add_edit_debt?debt_id={debt_id}") {
        const val DEBT_ID = "debt_id"
        fun routeWithArg(id: UUID? = null): String {
            val debtId = id?.toString() ?: ""
            return "add_edit_debt?$DEBT_ID=$debtId"
        }
    }

    data object DebtPayment : Screen("debt_payment/{debt_id}?payment_id={payment_id}") {
        const val DEBT_ID = "debt_id"
        const val PAYMENT_ID = "payment_id"
        fun routeWithArg(debtId: UUID, id: UUID? = null): String {
            val paymentId = id?.toString() ?: ""
            return "debt_payment/$debtId?$PAYMENT_ID=$paymentId"
        }
    }

    data object Transactions : Screen("transactions")
    data object AddEditTransaction :
        Screen("add_edit_transaction/{type}?transaction_id={transaction_id}&repeat={repeat}") {
        const val TYPE = "type"
        const val TRANSACTION_ID = "transaction_id"
        const val REPEAT = "repeat"
        fun routeWithArg(type: TransactionType, id: UUID? = null, repeat: Boolean = false): String {
            val transactionId = id?.toString() ?: ""
            return "add_edit_transaction/$type?$TRANSACTION_ID=$transactionId&$REPEAT=$repeat"
        }
    }

    data object EditTransfer : Screen("edit_transfer/{transfer_id}") {
        const val TRANSFER_ID = "transfer_id"
        fun routeWithArg(id: UUID): String {
            return "edit_transfer/$id"
        }
    }

    data object TransactionDetail : Screen("transaction_detail/{transaction_id}") {
        const val TRANSACTION_ID = "transaction_id"
        fun routeWithArg(id: UUID): String {
            return "transaction_detail/$id"
        }
    }

    data object Statistic : Screen("statistic")
    data object StatisticDetail : Screen("statistic_detail") {
        const val DATE_RANGE = "start_date_range"
        const val CATEGORY = "category"
    }

    data object SpendingPatterns : Screen("spending_patterns")

    data object BackupRestore : Screen("backup_restore")
}