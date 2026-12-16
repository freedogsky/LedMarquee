package com.ledmarquee.app.data

import android.content.Context
import com.ledmarquee.app.model.LedMarqueeConfig
import com.ledmarquee.app.model.MarqueeMath
import com.ledmarquee.app.model.ScrollDirection

class LedConfigStorage(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): LedMarqueeConfig {
        val default = LedMarqueeConfig()
        val directionName = prefs.getString(KEY_DIRECTION, default.direction.name)
        val direction = runCatching {
            ScrollDirection.valueOf(directionName ?: default.direction.name)
        }.getOrDefault(default.direction)

        return LedMarqueeConfig(
            text = prefs.getString(KEY_TEXT, default.text) ?: default.text,
            fontSizeSp = MarqueeMath.clampFontSize(
                prefs.getFloat(KEY_FONT_SIZE, default.fontSizeSp)
            ),
            textColorArgb = prefs.getInt(KEY_TEXT_COLOR, default.textColorArgb),
            backgroundColorArgb = prefs.getInt(KEY_BG_COLOR, default.backgroundColorArgb),
            scrollSpeedDpPerSec = MarqueeMath.clampSpeed(
                prefs.getFloat(KEY_SPEED, default.scrollSpeedDpPerSec)
            ),
            direction = direction,
            enableLedDots = prefs.getBoolean(KEY_LED_DOTS, default.enableLedDots),
            enableGlow = prefs.getBoolean(KEY_GLOW, default.enableGlow),
            enableBlink = prefs.getBoolean(KEY_BLINK, default.enableBlink),
            isBold = prefs.getBoolean(KEY_BOLD, default.isBold)
        )
    }

    fun save(config: LedMarqueeConfig) {
        prefs.edit()
            .putString(KEY_TEXT, config.text)
            .putFloat(KEY_FONT_SIZE, config.fontSizeSp)
            .putInt(KEY_TEXT_COLOR, config.textColorArgb)
            .putInt(KEY_BG_COLOR, config.backgroundColorArgb)
            .putFloat(KEY_SPEED, config.scrollSpeedDpPerSec)
            .putString(KEY_DIRECTION, config.direction.name)
            .putBoolean(KEY_LED_DOTS, config.enableLedDots)
            .putBoolean(KEY_GLOW, config.enableGlow)
            .putBoolean(KEY_BLINK, config.enableBlink)
            .putBoolean(KEY_BOLD, config.isBold)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "led_marquee_prefs"
        private const val KEY_TEXT = "text"
        private const val KEY_FONT_SIZE = "font_size_sp"
        private const val KEY_TEXT_COLOR = "text_color_argb"
        private const val KEY_BG_COLOR = "bg_color_argb"
        private const val KEY_SPEED = "scroll_speed_dp"
        private const val KEY_DIRECTION = "scroll_direction"
        private const val KEY_LED_DOTS = "enable_led_dots"
        private const val KEY_GLOW = "enable_glow"
        private const val KEY_BLINK = "enable_blink"
        private const val KEY_BOLD = "is_bold"
    }
}
