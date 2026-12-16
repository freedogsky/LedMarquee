package com.ledmarquee.app.ui

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.ledmarquee.app.model.LedMarqueeConfig
import com.ledmarquee.app.model.MarqueeMath
import kotlin.math.roundToInt

/**
 * High-performance LED marquee renderer supporting arbitrary giant text sizes,
 * smooth 60/120fps scrolling, multi-pass neon glow, blinking, and a hardware-friendly
 * tiled LED dot-matrix overlay.
 */
@Composable
fun LedMarqueeCanvas(
    config: LedMarqueeConfig,
    modifier: Modifier = Modifier,
    isPaused: Boolean = false,
    previewScale: Float = 1f
) {
    val density = LocalDensity.current
    var elapsedNanos by remember { mutableLongStateOf(0L) }

    // Advance animation clock smoothly on every vsync frame
    LaunchedEffect(isPaused) {
        if (isPaused) return@LaunchedEffect
        var lastFrameNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val delta = (now - lastFrameNanos).coerceAtLeast(0L)
            lastFrameNanos = now
            elapsedNanos += delta
        }
    }

    // Build reusable tiled LED dot-matrix mask paint
    val dotPitchPx = remember(density, previewScale) {
        val baseDp = (7.5f * previewScale).coerceAtLeast(3.5f)
        with(density) { baseDp.dp.toPx() }.roundToInt().coerceAtLeast(6)
    }

    val dotOverlayPaint = remember(dotPitchPx) {
        createLedDotOverlayPaint(dotPitchPx)
    }

    val textPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            isSubpixelText = true
            textAlign = Paint.Align.LEFT
        }
    }

    val glowOuterPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            textAlign = Paint.Align.LEFT
        }
    }

    val glowInnerPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            textAlign = Paint.Align.LEFT
        }
    }

    Canvas(modifier = modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas

        // Fill LED board background
        drawRect(color = Color(config.backgroundColorArgb))

        val displayText = config.text.ifBlank { " " }
        val elapsedSec = elapsedNanos / 1_000_000_000f
        val elapsedMs = elapsedNanos / 1_000_000L

        val visible = MarqueeMath.isBlinkVisible(
            elapsedMs = elapsedMs,
            intervalMs = config.blinkIntervalMs,
            enabled = config.enableBlink
        )

        val maxFontPx = (size.height * 0.94f).coerceAtLeast(24f)
        val fontSizePx = (config.fontSizeSp * previewScale).dp.toPx()
            .coerceIn(24f, maxFontPx)

        val speedPxPerSec = (config.scrollSpeedDpPerSec * previewScale).dp.toPx()

        val typeface = if (config.isBold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT

        textPaint.textSize = fontSizePx
        textPaint.typeface = typeface
        textPaint.color = config.textColorArgb

        val textWidthPx = textPaint.measureText(displayText)
        val xPos = MarqueeMath.computeScrollX(
            elapsedSec = elapsedSec,
            speedPxPerSec = speedPxPerSec,
            canvasWidthPx = size.width,
            textWidthPx = textWidthPx,
            direction = config.direction
        )

        val fontMetrics = textPaint.fontMetrics
        val baselineY = size.height / 2f - (fontMetrics.ascent + fontMetrics.descent) / 2f

        drawIntoCanvas { canvas ->
            val nativeCanvas = canvas.nativeCanvas

            if (visible) {
                if (config.enableGlow) {
                    val baseRgb = config.textColorArgb and 0x00FFFFFF

                    glowOuterPaint.textSize = fontSizePx
                    glowOuterPaint.typeface = typeface
                    glowOuterPaint.strokeWidth = (fontSizePx * 0.11f).coerceAtLeast(4f)
                    glowOuterPaint.color = (0x38 shl 24) or baseRgb
                    nativeCanvas.drawText(displayText, xPos, baselineY, glowOuterPaint)

                    glowInnerPaint.textSize = fontSizePx
                    glowInnerPaint.typeface = typeface
                    glowInnerPaint.strokeWidth = (fontSizePx * 0.05f).coerceAtLeast(2f)
                    glowInnerPaint.color = (0x66 shl 24) or baseRgb
                    nativeCanvas.drawText(displayText, xPos, baselineY, glowInnerPaint)
                }

                nativeCanvas.drawText(displayText, xPos, baselineY, textPaint)
            }

            if (config.enableLedDots) {
                nativeCanvas.drawRect(0f, 0f, size.width, size.height, dotOverlayPaint)
            }
        }
    }
}

/**
 * Generates a small tile bitmap with a transparent circular aperture on a dark bezel
 * and wraps it in a repeating BitmapShader for crisp, single-draw-call LED dot matrices.
 */
private fun createLedDotOverlayPaint(tilePx: Int): Paint {
    val bitmap = Bitmap.createBitmap(tilePx, tilePx, Bitmap.Config.ARGB_8888)
    val tileCanvas = AndroidCanvas(bitmap)

    // Dark grid mask between LED bulbs
    tileCanvas.drawColor(0xC8000000.toInt())

    // Punch a crisp circular LED bulb opening in the center of the tile
    val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
    }
    val center = tilePx / 2f
    val radius = tilePx * 0.37f
    tileCanvas.drawCircle(center, center, radius, holePaint)

    return Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
    }
}
