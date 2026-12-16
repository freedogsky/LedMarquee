package com.ledmarquee.app.model

enum class ScrollDirection {
    RIGHT_TO_LEFT,
    LEFT_TO_RIGHT
}

data class LedMarqueeConfig(
    val text: String = "欢迎光临！LED 大字跑马灯 ✨",
    val fontSizeSp: Float = 150f,
    val textColorArgb: Int = 0xFF00FF88.toInt(),
    val backgroundColorArgb: Int = 0xFF000000.toInt(),
    val scrollSpeedDpPerSec: Float = 220f,
    val direction: ScrollDirection = ScrollDirection.RIGHT_TO_LEFT,
    val enableLedDots: Boolean = true,
    val enableGlow: Boolean = true,
    val enableBlink: Boolean = false,
    val blinkIntervalMs: Long = 450L,
    val isBold: Boolean = true
)

object MarqueeMath {
    const val MIN_FONT_SIZE_SP = 36f
    const val MAX_FONT_SIZE_SP = 300f
    const val MIN_SPEED_DP_PER_SEC = 0f
    const val MAX_SPEED_DP_PER_SEC = 700f

    fun clampFontSize(sp: Float): Float {
        return sp.coerceIn(MIN_FONT_SIZE_SP, MAX_FONT_SIZE_SP)
    }

    fun clampSpeed(dpPerSec: Float): Float {
        return dpPerSec.coerceIn(MIN_SPEED_DP_PER_SEC, MAX_SPEED_DP_PER_SEC)
    }

    /**
     * Computes the horizontal left X coordinate (in pixels) for drawing scrolling text.
     * When [speedPxPerSec] <= 0, the text is centered horizontally.
     */
    fun computeScrollX(
        elapsedSec: Float,
        speedPxPerSec: Float,
        canvasWidthPx: Float,
        textWidthPx: Float,
        direction: ScrollDirection
    ): Float {
        if (canvasWidthPx <= 0f) return 0f
        if (speedPxPerSec <= 0.01f) {
            return (canvasWidthPx - textWidthPx) / 2f
        }
        val travelDistance = canvasWidthPx + textWidthPx
        if (travelDistance <= 0f) return 0f

        val rawOffset = (elapsedSec.coerceAtLeast(0f) * speedPxPerSec) % travelDistance
        return when (direction) {
            ScrollDirection.RIGHT_TO_LEFT -> canvasWidthPx - rawOffset
            ScrollDirection.LEFT_TO_RIGHT -> -textWidthPx + rawOffset
        }
    }

    /**
     * Returns whether text should be visible at [elapsedMs] when blinking is enabled.
     */
    fun isBlinkVisible(elapsedMs: Long, intervalMs: Long, enabled: Boolean): Boolean {
        if (!enabled || intervalMs <= 0L) return true
        val phase = (elapsedMs.coerceAtLeast(0L) / intervalMs) % 2L
        return phase == 0L
    }

    /**
     * Formats an ARGB integer as an uppercase #RRGGBB string.
     */
    fun formatRgbHex(argb: Int): String {
        val rgb = argb and 0x00FFFFFF
        return String.format(java.util.Locale.US, "#%06X", rgb)
    }

    /**
     * Parses #RRGGBB or RRGGBB into an opaque ARGB color int, or null if invalid.
     */
    fun parseRgbHexOrNull(input: String): Int? {
        val cleaned = input.trim().removePrefix("#")
        if (cleaned.length != 6) return null
        val rgb = cleaned.toIntOrNull(16) ?: return null
        return (0xFF000000.toInt()) or rgb
    }

    fun composeArgb(red: Int, green: Int, blue: Int): Int {
        val r = red.coerceIn(0, 255)
        val g = green.coerceIn(0, 255)
        val b = blue.coerceIn(0, 255)
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    fun redChannel(argb: Int): Int = (argb shr 16) and 0xFF
    fun greenChannel(argb: Int): Int = (argb shr 8) and 0xFF
    fun blueChannel(argb: Int): Int = argb and 0xFF
}
