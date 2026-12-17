package com.ledmarquee.app

import com.ledmarquee.app.model.MarqueeMath
import com.ledmarquee.app.model.ScrollDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MarqueeMathTest {

    @Test
    fun clampFontSize_respectsBounds() {
        assertEquals(MarqueeMath.MIN_FONT_SIZE_SP, MarqueeMath.clampFontSize(10f), 0.001f)
        assertEquals(MarqueeMath.MAX_FONT_SIZE_SP, MarqueeMath.clampFontSize(500f), 0.001f)
        assertEquals(150f, MarqueeMath.clampFontSize(150f), 0.001f)
    }

    @Test
    fun computeScrollX_centersWhenSpeedIsZero() {
        val x = MarqueeMath.computeScrollX(
            elapsedSec = 5f,
            speedPxPerSec = 0f,
            canvasWidthPx = 1000f,
            textWidthPx = 400f,
            direction = ScrollDirection.RIGHT_TO_LEFT
        )
        assertEquals(300f, x, 0.001f)
    }

    @Test
    fun computeScrollX_scrollsRightToLeftAndWraps() {
        val startX = MarqueeMath.computeScrollX(
            elapsedSec = 0f,
            speedPxPerSec = 200f,
            canvasWidthPx = 1000f,
            textWidthPx = 400f,
            direction = ScrollDirection.RIGHT_TO_LEFT
        )
        assertEquals(1000f, startX, 0.001f)

        val midX = MarqueeMath.computeScrollX(
            elapsedSec = 3f,
            speedPxPerSec = 200f,
            canvasWidthPx = 1000f,
            textWidthPx = 400f,
            direction = ScrollDirection.RIGHT_TO_LEFT
        )
        assertEquals(400f, midX, 0.001f)

        // Travel distance is 1000 + 400 = 1400 -> after 7s it wraps back to 1000
        val wrappedX = MarqueeMath.computeScrollX(
            elapsedSec = 7f,
            speedPxPerSec = 200f,
            canvasWidthPx = 1000f,
            textWidthPx = 400f,
            direction = ScrollDirection.RIGHT_TO_LEFT
        )
        assertEquals(1000f, wrappedX, 0.001f)
    }

    @Test
    fun computeScrollX_scrollsLeftToRight() {
        val startX = MarqueeMath.computeScrollX(
            elapsedSec = 0f,
            speedPxPerSec = 200f,
            canvasWidthPx = 1000f,
            textWidthPx = 400f,
            direction = ScrollDirection.LEFT_TO_RIGHT
        )
        assertEquals(-400f, startX, 0.001f)

        val movedX = MarqueeMath.computeScrollX(
            elapsedSec = 2.5f,
            speedPxPerSec = 200f,
            canvasWidthPx = 1000f,
            textWidthPx = 400f,
            direction = ScrollDirection.LEFT_TO_RIGHT
        )
        assertEquals(100f, movedX, 0.001f)
    }

    @Test
    fun colorHexFormattingAndParsing_roundTrips() {
        val color = MarqueeMath.composeArgb(0, 255, 136)
        assertEquals("#00FF88", MarqueeMath.formatRgbHex(color))
        assertEquals(color, MarqueeMath.parseRgbHexOrNull("#00FF88"))
        assertEquals(color, MarqueeMath.parseRgbHexOrNull("00ff88"))
        assertNull(MarqueeMath.parseRgbHexOrNull("#12345"))
        assertNull(MarqueeMath.parseRgbHexOrNull("ZZZZZZ"))
    }

    @Test
    fun isBlinkVisible_togglesPerInterval() {
        assertTrue(MarqueeMath.isBlinkVisible(elapsedMs = 0L, intervalMs = 500L, enabled = true))
        assertFalse(MarqueeMath.isBlinkVisible(elapsedMs = 500L, intervalMs = 500L, enabled = true))
        assertTrue(MarqueeMath.isBlinkVisible(elapsedMs = 1000L, intervalMs = 500L, enabled = true))
        assertTrue(MarqueeMath.isBlinkVisible(elapsedMs = 500L, intervalMs = 500L, enabled = false))
    }

    @Test
    fun clampSpeed_andChannels_handleEdgeValues() {
        assertEquals(0f, MarqueeMath.clampSpeed(-50f), 0.001f)
        assertEquals(MarqueeMath.MAX_SPEED_DP_PER_SEC, MarqueeMath.clampSpeed(9999f), 0.001f)

        val argb = MarqueeMath.composeArgb(300, -10, 128)
        assertEquals(255, MarqueeMath.redChannel(argb))
        assertEquals(0, MarqueeMath.greenChannel(argb))
        assertEquals(128, MarqueeMath.blueChannel(argb))

        assertEquals(
            0f,
            MarqueeMath.computeScrollX(1f, 200f, 0f, 300f, ScrollDirection.RIGHT_TO_LEFT),
            0.001f
        )
    }
}
