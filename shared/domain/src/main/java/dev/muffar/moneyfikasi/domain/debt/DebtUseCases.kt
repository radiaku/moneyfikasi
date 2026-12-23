package dev.muffar.moneyfikasi.domain.debt

data class DebtUseCases(
    val getDebts: GetDebts,
    val getDebt: GetDebt,
    val getDebtMovements: GetDebtMovements,
    val saveDebt: SaveDebt,
    val deleteDebt: DeleteDebt,
    val saveDebtPayment: SaveDebtPayment,
    val deleteDebtPayment: DeleteDebtPayment,
)
