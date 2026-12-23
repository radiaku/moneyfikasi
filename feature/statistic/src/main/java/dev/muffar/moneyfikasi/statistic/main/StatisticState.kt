package dev.muffar.moneyfikasi.statistic.main

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.domain.transaction.TransactionDateFilter
import dev.muffar.moneyfikasi.statistic.main.component.StatisticSheetType
import dev.muffar.moneyfikasi.utils.startOfMonth
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime

data class StatisticState(
    val income : List<CategoryTotal> = emptyList(),
    val expense : List<CategoryTotal> = emptyList(),
    val categories : Set<Category> = emptySet(),
    val wallets : Set<Wallet> = emptySet(),
    val filter : TransactionDateFilter = TransactionDateFilter.MONTHLY,
    val currentLocalDateTime : LocalDateTime = LocalDateTime.now().with(LocalTime.MIN),
    val startDateRange  : Long = LocalDateTime.now().startOfMonth(),
    val endDateRange  : Long = LocalDateTime.now().startOfMonth(),
    val sheetType : StatisticSheetType? = null,
    val tabs : List<String> = CategoryType.entries.map { it.name }.reversed(),
)
