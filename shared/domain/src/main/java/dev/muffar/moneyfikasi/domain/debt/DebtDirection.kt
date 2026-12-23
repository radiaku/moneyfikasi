package dev.muffar.moneyfikasi.domain.debt

enum class DebtDirection {
    /** Utang: the user owes someone. */
    BORROWED,

    /** Piutang: someone owes the user. */
    LENT;

    /** What borrowing or lending [amount] does to a wallet. */
    fun startChange(amount: Double): Double = if (this == BORROWED) amount else -amount

    /** What paying back [amount] does to a wallet: the opposite of how the debt started. */
    fun paymentChange(amount: Double): Double = -startChange(amount)
}
