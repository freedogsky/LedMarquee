package com.ledmarquee.app.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.ledmarquee.app.model.LedMarqueeConfig
import com.ledmarquee.app.model.MarqueeMath
import kotlinx.coroutines.delay

@Composable
fun FullScreenLedScreen(
    config: LedMarqueeConfig,
    onConfigChange: (LedMarqueeConfig) -> Unit,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    var isPaused by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    var hudTouchCount by remember { mutableStateOf(0) }

    BackHandler(onBack = onExit)

    // Auto-hide the overlay HUD after 3 seconds of inactivity
    LaunchedEffect(showControls, hudTouchCount) {
        if (showControls) {
            delay(3000L)
            showControls = false
        }
    }

    // Lock landscape orientation, enable immersive edge-to-edge full screen, keep screen awake
    DisposableEffect(context) {
        val activity = context.findActivity()
        val window = activity?.window
        val originalOrientation = activity?.requestedOrientation
            ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        if (window != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                window.attributes = window.attributes.apply {
                    layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val controller = WindowInsetsControllerCompat(window, window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }

        onDispose {
            activity?.requestedOrientation = originalOrientation
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            if (window != null) {
                val controller = WindowInsetsControllerCompat(window, window.decorView)
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                showControls = !showControls
            }
    ) {
        LedMarqueeCanvas(
            config = config,
            isPaused = isPaused,
            previewScale = 1f,
            modifier = Modifier.fillMaxSize()
        )

        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black.copy(alpha = 0.72f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudButton(text = "◀ 返回编辑", onClick = onExit)
                HudButton(
                    text = if (isPaused) "▶ 继续" else "⏸ 暂停",
                    onClick = {
                        hudTouchCount++
                        isPaused = !isPaused
                    }
                )
                HudButton(
                    text = "减速",
                    onClick = {
                        hudTouchCount++
                        val next = MarqueeMath.clampSpeed(config.scrollSpeedDpPerSec - 60f)
                        onConfigChange(config.copy(scrollSpeedDpPerSec = next))
                    }
                )
                HudButton(
                    text = "加速",
                    onClick = {
                        hudTouchCount++
                        val next = MarqueeMath.clampSpeed(config.scrollSpeedDpPerSec + 60f)
                        onConfigChange(config.copy(scrollSpeedDpPerSec = next))
                    }
                )
                HudButton(
                    text = if (config.enableLedDots) "点阵:开" else "点阵:关",
                    onClick = {
                        hudTouchCount++
                        onConfigChange(config.copy(enableLedDots = !config.enableLedDots))
                    }
                )
            }
        }
    }
}

@Composable
private fun HudButton(
    text: String,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = Color(0xFF21262D),
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(text = text)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
