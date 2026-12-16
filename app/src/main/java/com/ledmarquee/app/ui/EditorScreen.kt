package com.ledmarquee.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ledmarquee.app.model.LedMarqueeConfig
import com.ledmarquee.app.model.MarqueeMath
import com.ledmarquee.app.model.ScrollDirection
import kotlin.math.roundToInt

private val QuickPhrases = listOf(
    "欢迎光临！✨",
    "演唱会加油！🔥",
    "接机：贵宾请跟我走",
    "生日快乐 🎂",
    "前方高能，请注意！",
    "全场一起嗨！"
)

@Composable
fun EditorScreen(
    config: LedMarqueeConfig,
    onConfigChange: (LedMarqueeConfig) -> Unit,
    onLaunchFullScreen: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0E14))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top header + real-time LED preview
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "LED 大字跑马灯",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "点击预览全屏",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF00FF88),
                    modifier = Modifier.clickable { onLaunchFullScreen() }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Live LED preview box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.5.dp, Color(0xFF2B3442), RoundedCornerShape(16.dp))
                    .clickable { onLaunchFullScreen() }
            ) {
                LedMarqueeCanvas(
                    config = config,
                    modifier = Modifier.fillMaxSize(),
                    previewScale = 0.42f
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "实时预览 · 点我横屏",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Scrollable customization panel
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Text input card
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "显示文字",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    if (config.text.isNotEmpty()) {
                        TextButton(
                            onClick = { onConfigChange(config.copy(text = "")) }
                        ) {
                            Text("清空", color = Color(0xFF8B949E))
                        }
                    }
                }

                OutlinedTextField(
                    value = config.text,
                    onValueChange = { onConfigChange(config.copy(text = it)) },
                    placeholder = { Text("输入要滚动的 LED 大字内容...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickPhrases.forEach { phrase ->
                        FilterChip(
                            selected = config.text == phrase,
                            onClick = { onConfigChange(config.copy(text = phrase)) },
                            label = { Text(phrase, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF00FF88).copy(alpha = 0.2f),
                                selectedLabelColor = Color(0xFF00FF88)
                            )
                        )
                    }
                }
            }

            // Font size & speed card
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "文字大小",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        text = "${config.fontSizeSp.roundToInt()} dp",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF00FF88)
                    )
                }

                Slider(
                    value = config.fontSizeSp,
                    onValueChange = {
                        onConfigChange(config.copy(fontSizeSp = MarqueeMath.clampFontSize(it)))
                    },
                    valueRange = MarqueeMath.MIN_FONT_SIZE_SP..MarqueeMath.MAX_FONT_SIZE_SP,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00FF88),
                        activeTrackColor = Color(0xFF00FF88)
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("小" to 80f, "中" to 140f, "大" to 210f, "超大" to 280f).forEach { (label, sizeVal) ->
                        FilterChip(
                            selected = kotlin.math.abs(config.fontSizeSp - sizeVal) < 12f,
                            onClick = { onConfigChange(config.copy(fontSizeSp = sizeVal)) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF00FF88).copy(alpha = 0.2f),
                                selectedLabelColor = Color(0xFF00FF88)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "滚动速度",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        text = if (config.scrollSpeedDpPerSec <= 1f) {
                            "静止居中"
                        } else {
                            "${config.scrollSpeedDpPerSec.roundToInt()} dp/s"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF00E5FF)
                    )
                }

                Slider(
                    value = config.scrollSpeedDpPerSec,
                    onValueChange = {
                        onConfigChange(config.copy(scrollSpeedDpPerSec = MarqueeMath.clampSpeed(it)))
                    },
                    valueRange = MarqueeMath.MIN_SPEED_DP_PER_SEC..MarqueeMath.MAX_SPEED_DP_PER_SEC,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00E5FF),
                        activeTrackColor = Color(0xFF00E5FF)
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = config.direction == ScrollDirection.RIGHT_TO_LEFT,
                        onClick = {
                            onConfigChange(config.copy(direction = ScrollDirection.RIGHT_TO_LEFT))
                        },
                        label = { Text("← 从右向左滚") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF00E5FF).copy(alpha = 0.2f),
                            selectedLabelColor = Color(0xFF00E5FF)
                        )
                    )
                    FilterChip(
                        selected = config.direction == ScrollDirection.LEFT_TO_RIGHT,
                        onClick = {
                            onConfigChange(config.copy(direction = ScrollDirection.LEFT_TO_RIGHT))
                        },
                        label = { Text("从左向右滚 →") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF00E5FF).copy(alpha = 0.2f),
                            selectedLabelColor = Color(0xFF00E5FF)
                        )
                    )
                }
            }

            // Text color & background color card
            SectionCard {
                ColorPickerSection(
                    title = "文字颜色",
                    selectedColorArgb = config.textColorArgb,
                    presets = LedTextColorPresets,
                    onColorSelected = { onConfigChange(config.copy(textColorArgb = it)) }
                )

                Spacer(modifier = Modifier.height(14.dp))

                ColorPickerSection(
                    title = "背景颜色",
                    selectedColorArgb = config.backgroundColorArgb,
                    presets = LedBackgroundColorPresets,
                    onColorSelected = { onConfigChange(config.copy(backgroundColorArgb = it)) }
                )
            }

            // Visual effects switches card
            SectionCard {
                Text(
                    text = "LED 显示特效",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))

                EffectSwitchRow(
                    title = "LED 点阵效果",
                    subtitle = "经典灯珠点阵网格质感",
                    checked = config.enableLedDots,
                    onCheckedChange = { onConfigChange(config.copy(enableLedDots = it)) }
                )
                EffectSwitchRow(
                    title = "霓虹发光效果",
                    subtitle = "文字边缘柔和发光晕",
                    checked = config.enableGlow,
                    onCheckedChange = { onConfigChange(config.copy(enableGlow = it)) }
                )
                EffectSwitchRow(
                    title = "文字闪烁",
                    subtitle = "高注目度节奏闪烁模式",
                    checked = config.enableBlink,
                    onCheckedChange = { onConfigChange(config.copy(enableBlink = it)) }
                )
                EffectSwitchRow(
                    title = "加粗字体",
                    subtitle = "远处观看更清晰醒目",
                    checked = config.isBold,
                    onCheckedChange = { onConfigChange(config.copy(isBold = it)) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Bottom CTA button
        Surface(
            color = Color(0xFF11161F),
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = onLaunchFullScreen,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00FF88),
                    contentColor = Color(0xFF06130C)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(54.dp)
            ) {
                Text(
                    text = "▶  全屏播放 LED 大字",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SectionCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF161B22))
            .padding(14.dp)
    ) {
        content()
    }
}

@Composable
private fun EffectSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF8B949E)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF06130C),
                checkedTrackColor = Color(0xFF00FF88)
            )
        )
    }
}
