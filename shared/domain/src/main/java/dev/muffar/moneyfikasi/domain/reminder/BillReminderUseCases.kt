package dev.muffar.moneyfikasi.domain.reminder

data class BillReminderUseCases(
    val getBillReminderSettings: GetBillReminderSettings,
    val saveBillReminderSettings: SaveBillReminderSettings,
    val resumeBillReminders: ResumeBillReminders,
    val sendBillReminders: SendBillReminders,
)
