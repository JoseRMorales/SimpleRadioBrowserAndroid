package dev.josermorales.simpleradiobrowser

import android.graphics.Color
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.josermorales.simpleradiobrowser.playback.note
import dev.josermorales.simpleradiobrowser.ui.HomeScreen
import dev.josermorales.simpleradiobrowser.ui.HomeViewModel
import dev.josermorales.simpleradiobrowser.ui.theme.AppTheme

/** The app's only window. */
class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<HomeViewModel> {
        viewModelFactory {
            initializer {
                val container = (application as App).container
                HomeViewModel(
                    container.stationRepository,
                    container.libraryRepository,
                    container.appUpdater,
                    container.buttonLog
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            AppTheme {
                HomeScreen(viewModel)
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        (application as App).container.buttonLog.note(event, sender = null)
        return super.onKeyDown(keyCode, event)
    }
}
