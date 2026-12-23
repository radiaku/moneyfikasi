package dev.muffar.moneyfikasi.domain.reminder

interface BillNotifier {
    /** False when the user doesn't allow the app to show notifications. */
    fun canNotify(): Boolean
    fun show(reminder: BillReminder)
}
