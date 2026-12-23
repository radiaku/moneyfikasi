package dev.muffar.moneyfikasi.data.db

import androidx.room.testing.MigrationTestHelper
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        MoneyfikasiDatabase::class.java
    )

    @Test
    fun migrate2To3_keepsOldRowsAndAddsRecurringTable() {
        helper.createDatabase(TEST_DB, 2).apply {
            execSQL(
                "INSERT INTO wallets (id, name, icon, color, balance, is_active) " +
                        "VALUES ('w1', 'Cash', 'icon', 1, 500.0, 1)"
            )
            execSQL(
                "INSERT INTO categories (id, name, icon, color, type, is_active) " +
                        "VALUES ('c1', 'Food', 'icon', 1, 'EXPENSE', 1)"
            )
            execSQL(
                "INSERT INTO transactions (id, wallet_id, category_id, type, amount, date, note) " +
                        "VALUES ('t1', 'w1', 'c1', 'EXPENSE', 25.0, 1700000000000, 'lunch')"
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 3, true, MIGRATION_2_3)

        db.query("SELECT balance FROM wallets WHERE id = 'w1'").use {
            assertEquals(1, it.count)
            it.moveToFirst()
            assertEquals(500.0, it.getDouble(0), 0.0)
        }
        db.query("SELECT note FROM transactions WHERE id = 't1'").use {
            assertEquals(1, it.count)
            it.moveToFirst()
            assertEquals("lunch", it.getString(0))
        }
        db.query("SELECT id FROM categories WHERE id = 'c1'").use { assertEquals(1, it.count) }

        db.execSQL(
            "INSERT INTO recurring_transactions (id, name, type, amount, wallet_id, category_id, " +
                    "day_of_month, next_date, total_payments, paid_count, is_active, note) " +
                    "VALUES ('r1', 'Motor', 'EXPENSE', 100.0, 'w1', 'c1', 5, 19700, 24, 0, 1, NULL)"
        )
        db.query("SELECT name FROM recurring_transactions").use {
            assertEquals(1, it.count)
            it.moveToFirst()
            assertEquals("Motor", it.getString(0))
        }
    }

    @Test
    fun migrate3To4_keepsOldRowsAndAddsTransfersTable() {
        helper.createDatabase(TEST_DB, 3).apply {
            execSQL(
                "INSERT INTO wallets (id, name, icon, color, balance, is_active) " +
                        "VALUES ('w1', 'BCA', 'icon', 1, 500.0, 1), ('w2', 'Gopay', 'icon', 1, 20.0, 1)"
            )
            execSQL(
                "INSERT INTO categories (id, name, icon, color, type, is_active) " +
                        "VALUES ('c1', 'Other', 'icon', 1, 'EXPENSE', 1)"
            )
            execSQL(
                "INSERT INTO transactions (id, wallet_id, category_id, type, amount, date, note) " +
                        "VALUES ('t1', 'w1', 'c1', 'EXPENSE', 25.0, 1700000000000, 'fee')"
            )
            execSQL(
                "INSERT INTO recurring_transactions (id, name, type, amount, wallet_id, " +
                        "category_id, day_of_month, next_date, total_payments, paid_count, " +
                        "is_active, note) " +
                        "VALUES ('r1', 'Motor', 'EXPENSE', 100.0, 'w1', 'c1', 5, 19700, 24, 3, 1, NULL)"
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 4, true, MIGRATION_3_4)

        db.query("SELECT SUM(balance) FROM wallets").use {
            it.moveToFirst()
            assertEquals(520.0, it.getDouble(0), 0.0)
        }
        db.query("SELECT note FROM transactions WHERE id = 't1'").use { assertEquals(1, it.count) }
        db.query("SELECT paid_count FROM recurring_transactions WHERE id = 'r1'").use {
            it.moveToFirst()
            assertEquals(3, it.getInt(0))
        }

        db.execSQL(
            "INSERT INTO transfers (id, from_wallet_id, to_wallet_id, amount, date, note, " +
                    "fee_transaction_id) VALUES ('x1', 'w1', 'w2', 50.0, 1700000000000, NULL, 't1')"
        )
        db.query("SELECT amount FROM transfers").use { assertEquals(1, it.count) }
    }

    private companion object {
        const val TEST_DB = "migration-test"
    }
}
