package dev.muffar.moneyfikasi

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import dev.muffar.moneyfikasi.common_ui.theme.MoneyfikasiTheme
import dev.muffar.moneyfikasi.domain.appearance.ThemeMode
import java.util.UUID

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: RootViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Not again after a rotation, which brings back the same intent.
        if (savedInstanceState == null) openBill(intent)
        addOnNewIntentListener { openBill(it) }
        setContent {
            // Nothing is drawn until the setting is known, so the app never starts in the wrong theme.
            val themeMode by viewModel.themeMode.collectAsState()
            themeMode?.let { mode ->
                val darkTheme = mode.isDark()
                SystemBars(darkTheme)
                MoneyfikasiTheme(darkTheme = darkTheme) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        val billToOpen by viewModel.billToOpen.collectAsState()
                        MoneyfikasiApp(
                            navController = rememberNavController(),
                            billToOpen = billToOpen,
                            onBillOpened = viewModel::onBillOpened
                        )
                    }
                }
            }
        }
    }

    /**
     * Sees through to the app behind the system bars, with icons that suit the app's theme. The
     * default style follows the phone's theme instead, and puts a grey band behind the buttons.
     */
    @Composable
    private fun SystemBars(darkTheme: Boolean) {
        DisposableEffect(darkTheme) {
            val style = if (darkTheme) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, SCRIM_WITHOUT_DARK_ICONS)
            }
            enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            onDispose {}
        }
    }

    /** Other apps can start this activity too, so the id may be anything. */
    private fun openBill(intent: Intent) {
        val id = intent.getStringExtra(EXTRA_RECURRING_ID) ?: return
        runCatching { UUID.fromString(id) }.onSuccess { viewModel.openBill(it) }
    }

    companion object {
        private const val EXTRA_RECURRING_ID = "recurring_id"

        /** Android 7 can't draw dark navigation buttons, so they need something dark behind them. */
        private val SCRIM_WITHOUT_DARK_ICONS = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

        fun openBillIntent(context: Context, recurringId: UUID): Intent =
            Intent(context, MainActivity::class.java)
                .putExtra(EXTRA_RECURRING_ID, recurringId.toString())
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }
}

@Composable
private fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}
