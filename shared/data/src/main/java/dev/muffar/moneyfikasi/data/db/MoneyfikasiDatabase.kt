package dev.muffar.moneyfikasi.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import dev.muffar.moneyfikasi.data.category.CategoryDao
import dev.muffar.moneyfikasi.data.debt.DebtDao
import dev.muffar.moneyfikasi.data.debt.DebtEntity
import dev.muffar.moneyfikasi.data.debt.DebtPaymentEntity
import dev.muffar.moneyfikasi.data.loan.LoanDao
import dev.muffar.moneyfikasi.data.recurring.RecurringTransactionDao
import dev.muffar.moneyfikasi.data.transaction.TransactionDao
import dev.muffar.moneyfikasi.data.transfer.TransferDao
import dev.muffar.moneyfikasi.data.transfer.TransferEntity
import dev.muffar.moneyfikasi.data.wallet.WalletDao
import dev.muffar.moneyfikasi.data.category.CategoryEntity
import dev.muffar.moneyfikasi.data.loan.LoanEntity
import dev.muffar.moneyfikasi.data.recurring.RecurringTransactionEntity
import dev.muffar.moneyfikasi.data.transaction.TransactionEntity
import dev.muffar.moneyfikasi.data.wallet.WalletEntity

@Database(
    version = 5,
    entities = [
        CategoryEntity::class,
        TransactionEntity::class,
        WalletEntity::class,
        LoanEntity::class,
        RecurringTransactionEntity::class,
        TransferEntity::class,
        DebtEntity::class,
        DebtPaymentEntity::class
    ],
    exportSchema = true
)
@TypeConverters(RoomTypeConverters::class)
abstract class MoneyfikasiDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun walletDao(): WalletDao
    abstract fun loanDao(): LoanDao
    abstract fun recurringTransactionDao(): RecurringTransactionDao
    abstract fun transferDao(): TransferDao
    abstract fun debtDao(): DebtDao

    companion object {
        const val DATABASE_NAME = "moneyfikasi"
        const val DATABASE_BACKUP_NAME = "moneyfikasi_backup"
        const val SQLITE_WAL_FILE_SUFFIX = "-wal"
        const val SQLITE_SHM_FILE_SUFFIX = "-shm"

        fun create(applicationContext: Context): MoneyfikasiDatabase {
            return Room
                .databaseBuilder(
                    applicationContext,
                    MoneyfikasiDatabase::class.java,
                    DATABASE_NAME
                )
                .createFromAsset("moneyfikasi.db")
                .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                .fallbackToDestructiveMigrationFrom(1)
                .build()
        }
    }
}

/** Adds the recurring_transactions table. The SQL is copied from schemas/.../3.json. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `recurring_transactions` (" +
                    "`id` TEXT NOT NULL, `name` TEXT NOT NULL, `type` TEXT NOT NULL, " +
                    "`amount` REAL NOT NULL, `wallet_id` TEXT NOT NULL, " +
                    "`category_id` TEXT NOT NULL, `day_of_month` INTEGER NOT NULL, " +
                    "`next_date` INTEGER NOT NULL, `total_payments` INTEGER, " +
                    "`paid_count` INTEGER NOT NULL, `is_active` INTEGER NOT NULL, " +
                    "`note` TEXT, PRIMARY KEY(`id`), " +
                    "FOREIGN KEY(`wallet_id`) REFERENCES `wallets`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE , " +
                    "FOREIGN KEY(`category_id`) REFERENCES `categories`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE )"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_recurring_transactions_wallet_id` " +
                    "ON `recurring_transactions` (`wallet_id`)"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_recurring_transactions_category_id` " +
                    "ON `recurring_transactions` (`category_id`)"
        )
    }
}

/** Adds the transfers table. The SQL is copied from schemas/.../4.json. */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `transfers` (" +
                    "`id` TEXT NOT NULL, `from_wallet_id` TEXT NOT NULL, " +
                    "`to_wallet_id` TEXT NOT NULL, `amount` REAL NOT NULL, " +
                    "`date` INTEGER NOT NULL, `note` TEXT, `fee_transaction_id` TEXT, " +
                    "PRIMARY KEY(`id`), " +
                    "FOREIGN KEY(`from_wallet_id`) REFERENCES `wallets`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE , " +
                    "FOREIGN KEY(`to_wallet_id`) REFERENCES `wallets`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE , " +
                    "FOREIGN KEY(`fee_transaction_id`) REFERENCES `transactions`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE SET NULL )"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transfers_from_wallet_id` " +
                    "ON `transfers` (`from_wallet_id`)"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transfers_to_wallet_id` " +
                    "ON `transfers` (`to_wallet_id`)"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transfers_fee_transaction_id` " +
                    "ON `transfers` (`fee_transaction_id`)"
        )
    }
}

/** Adds the debts and debt_payments tables. The SQL has to match schemas/.../5.json. */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `debts` (" +
                    "`id` TEXT NOT NULL, `direction` TEXT NOT NULL, `person` TEXT NOT NULL, " +
                    "`amount` REAL NOT NULL, `date` INTEGER NOT NULL, `due_date` INTEGER, " +
                    "`wallet_id` TEXT, `note` TEXT, PRIMARY KEY(`id`), " +
                    "FOREIGN KEY(`wallet_id`) REFERENCES `wallets`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE SET NULL )"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_debts_wallet_id` ON `debts` (`wallet_id`)"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `debt_payments` (" +
                    "`id` TEXT NOT NULL, `debt_id` TEXT NOT NULL, `amount` REAL NOT NULL, " +
                    "`date` INTEGER NOT NULL, `wallet_id` TEXT, `note` TEXT, PRIMARY KEY(`id`), " +
                    "FOREIGN KEY(`debt_id`) REFERENCES `debts`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE , " +
                    "FOREIGN KEY(`wallet_id`) REFERENCES `wallets`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE SET NULL )"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_debt_payments_debt_id` " +
                    "ON `debt_payments` (`debt_id`)"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_debt_payments_wallet_id` " +
                    "ON `debt_payments` (`wallet_id`)"
        )
    }
}
