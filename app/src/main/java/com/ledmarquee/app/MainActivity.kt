package com.ledmarquee.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.ledmarquee.app.data.LedConfigStorage
import com.ledmarquee.app.ui.EditorScreen
import com.ledmarquee.app.ui.FullScreenLedScreen

private val LedDarkColorScheme = darkColorScheme(
    primary = Color(0xFF00FF88),
    onPrimary = Color(0xFF06130C),
    secondary = Color(0xFF00E5FF),
    background = Color(0xFF0B0E14),
    surface = Color(0xFF161B22),
    onBackground = Color.White,
    onSurface = Color.White
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val storage = LedConfigStorage(applicationContext)

        setContent {
            MaterialTheme(colorScheme = LedDarkColorScheme) {
                var config by remember { mutableStateOf(storage.load()) }
                var isFullScreen by remember { mutableStateOf(false) }

                val updateConfig: (com.ledmarquee.app.model.LedMarqueeConfig) -> Unit = { updated ->
                    config = updated
                    storage.save(updated)
                }

                if (isFullScreen) {
                    FullScreenLedScreen(
                        config = config,
                        onConfigChange = updateConfig,
                        onExit = { isFullScreen = false }
                    )
                } else {
                    EditorScreen(
                        config = config,
                        onConfigChange = updateConfig,
                        onLaunchFullScreen = { isFullScreen = true }
                    )
                }
            }
        }
    }
}
