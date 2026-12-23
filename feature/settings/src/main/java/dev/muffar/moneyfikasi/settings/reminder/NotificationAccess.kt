package dev.muffar.moneyfikasi.settings.reminder

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

/** Whether the phone lets the app show notifications, and how to ask for it. */
@Stable
class NotificationAccess internal constructor(private val context: Context) {

    var isAllowed by mutableStateOf(context.canNotify())
        private set

    /** True after the user, or the phone on their behalf, said no. */
    var wasRefused by mutableStateOf(false)
        private set

    internal var askPermission: () -> Unit = {}
    private var onAllowed: () -> Unit = {}

    /** Runs [onAllowed] once notifications are allowed, after asking for it when needed. */
    fun request(onAllowed: () -> Unit) {
        refresh()
        when {
            isAllowed -> onAllowed()
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                this.onAllowed = onAllowed
                askPermission()
            }

            else -> wasRefused = true
        }
    }

    fun openPhoneSettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        } else {
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null)
            )
        }
        context.startActivity(intent)
    }

    internal fun refresh() {
        isAllowed = context.canNotify()
        if (isAllowed) wasRefused = false
    }

    internal fun onAnswer() {
        refresh()
        if (isAllowed) onAllowed() else wasRefused = true
    }
}

@Composable
fun rememberNotificationAccess(): NotificationAccess {
    val context = LocalContext.current
    val access = remember(context) { NotificationAccess(context) }
    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { access.onAnswer() }

    access.askPermission = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // The user can change it in the phone's settings and come back.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) access.refresh()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    return access
}

private fun Context.canNotify() = NotificationManagerCompat.from(this).areNotificationsEnabled()
