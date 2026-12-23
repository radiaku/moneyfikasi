package dev.muffar.moneyfikasi.data.db

import androidx.room.TypeConverter
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.domain.debt.DebtDirection
import dev.muffar.moneyfikasi.domain.loan.LoanType
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import org.threeten.bp.Instant
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId
import java.util.UUID

class RoomTypeConverters {

    // Room also calls a converter for an empty column, so one whose columns can be empty takes null.

    @TypeConverter
    fun saveUUID(uuid: UUID?): String? = uuid?.toString()

    @TypeConverter
    fun parseUUID(uuid: String?): UUID? = uuid?.let { UUID.fromString(it) }

    @TypeConverter
    fun saveDate(date: LocalDateTime): Long =
        date.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    @TypeConverter
    fun parseDate(date: Long): LocalDateTime =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(date), ZoneId.systemDefault())

    @TypeConverter
    fun saveLocalDate(date: LocalDate?): Long? = date?.toEpochDay()

    @TypeConverter
    fun parseLocalDate(date: Long?): LocalDate? = date?.let { LocalDate.ofEpochDay(it) }

    @TypeConverter
    fun saveCategoryType(type: CategoryType): String = type.name

    @TypeConverter
    fun parseCategoryType(type: String): CategoryType = CategoryType.valueOf(type)

    @TypeConverter
    fun saveDebtDirection(direction: DebtDirection): String = direction.name

    @TypeConverter
    fun parseDebtDirection(direction: String): DebtDirection = DebtDirection.valueOf(direction)

    @TypeConverter
    fun saveLoanType(type: LoanType): String = type.name

    @TypeConverter
    fun parseLoanType(type: String): LoanType = LoanType.valueOf(type)

    @TypeConverter
    fun saveTransactionType(type: TransactionType): String = type.name

    @TypeConverter
    fun parseTransactionType(type: String): TransactionType = TransactionType.valueOf(type)
}