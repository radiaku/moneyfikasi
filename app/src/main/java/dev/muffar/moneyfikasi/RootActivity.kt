package dev.muffar.moneyfikasi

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

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: RootViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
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
                        MoneyfikasiApp(navController = rememberNavController())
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

    private companion object {
        /** Android 7 can't draw dark navigation buttons, so they need something dark behind them. */
        val SCRIM_WITHOUT_DARK_ICONS = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}

@Composable
private fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}
