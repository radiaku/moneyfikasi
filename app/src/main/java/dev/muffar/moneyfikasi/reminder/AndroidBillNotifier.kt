package dev.muffar.moneyfikasi.reminder

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.muffar.moneyfikasi.MainActivity
import dev.muffar.moneyfikasi.domain.reminder.BillNotifier
import dev.muffar.moneyfikasi.domain.reminder.BillReminder
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.formatThousand
import javax.inject.Inject

/** One notification per bill. Tapping it opens the recurring item. */
class AndroidBillNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) : BillNotifier {

    private val manager = NotificationManagerCompat.from(context)

    override fun canNotify(): Boolean = manager.areNotificationsEnabled()

    // SendBillReminders checks canNotify() first, which includes the permission.
    @SuppressLint("MissingPermission")
    override fun show(reminder: BillReminder) {
        createChannel()
        val text = reminder.text()
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(ContextCompat.getColor(context, R.color.notification))
            .setContentTitle(reminder.title())
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(reminder.openIntent())
            .setAutoCancel(true)
            .build()
        manager.notify(reminder.key.toString(), NOTIFICATION_ID, notification)
    }

    private fun createChannel() {
        manager.createNotificationChannel(
            NotificationChannelCompat
                .Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.bill_reminders))
                .build()
        )
    }

    private fun BillReminder.title(): String =
        if (daysLeft == 1) {
            context.getString(R.string.bill_due_tomorrow)
        } else {
            context.getString(R.string.bill_due_in_days, daysLeft)
        }

    private fun BillReminder.text(): String {
        val recurring = payment.recurring
        val bill = context.getString(
            R.string.bill_reminder_text,
            payment.label,
            recurring.amount.toLong().formatThousand(),
            recurring.wallet.name
        )
        if (shortfall <= 0.0) return bill
        val short = context.getString(
            R.string.bill_reminder_short,
            recurring.wallet.name,
            shortfall.toLong().formatThousand()
        )
        return "$bill\n$short"
    }

    private fun BillReminder.openIntent(): PendingIntent = PendingIntent.getActivity(
        context,
        key.hashCode(),
        MainActivity.openBillIntent(context, payment.recurring.id),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private companion object {
        const val CHANNEL_ID = "bill_reminders"
        const val NOTIFICATION_ID = 1
    }
}
