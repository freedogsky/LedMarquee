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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ledmarquee.app.model.MarqueeMath

data class ColorPreset(val label: String, val argb: Int)

val LedTextColorPresets = listOf(
    ColorPreset("荧光绿", 0xFF00FF88.toInt()),
    ColorPreset("经典红", 0xFFFF2A2A.toInt()),
    ColorPreset("冰河蓝", 0xFF00E5FF.toInt()),
    ColorPreset("琥珀黄", 0xFFFFD600.toInt()),
    ColorPreset("赛博粉", 0xFFFF2E93.toInt()),
    ColorPreset("纯白", 0xFFFFFFFF.toInt()),
    ColorPreset("烈焰橙", 0xFFFF6D00.toInt()),
    ColorPreset("电光紫", 0xFFBB86FC.toInt())
)

val LedBackgroundColorPresets = listOf(
    ColorPreset("纯黑", 0xFF000000.toInt()),
    ColorPreset("深蓝夜", 0xFF061128.toInt()),
    ColorPreset("暗酒红", 0xFF26040C.toInt()),
    ColorPreset("深墨绿", 0xFF031E14.toInt()),
    ColorPreset("暗紫", 0xFF190629.toInt()),
    ColorPreset("深灰", 0xFF1E222A.toInt())
)

@Composable
fun ColorPickerSection(
    title: String,
    selectedColorArgb: Int,
    presets: List<ColorPreset>,
    onColorSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCustomPicker by remember { mutableStateOf(false) }
    var hexInput by remember { mutableStateOf(MarqueeMath.formatRgbHex(selectedColorArgb)) }

    LaunchedEffect(selectedColorArgb) {
        val formatted = MarqueeMath.formatRgbHex(selectedColorArgb)
        if (MarqueeMath.parseRgbHexOrNull(hexInput) != selectedColorArgb) {
            hexInput = formatted
        }
    }

    val red = MarqueeMath.redChannel(selectedColorArgb)
    val green = MarqueeMath.greenChannel(selectedColorArgb)
    val blue = MarqueeMath.blueChannel(selectedColorArgb)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(selectedColorArgb))
                        .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = MarqueeMath.formatRgbHex(selectedColorArgb),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF9BA7B4)
                )
            }

            TextButton(onClick = { showCustomPicker = !showCustomPicker }) {
                Text(
                    text = if (showCustomPicker) "收起调色" else "自定义调色",
                    color = Color(0xFF00FF88)
                )
            }
        }

        // Preset circular color swatches
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            presets.forEach { preset ->
                val isSelected = preset.argb == selectedColorArgb
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onColorSelected(preset.argb) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(preset.argb))
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.25f),
                                shape = CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = preset.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) Color.White else Color(0xFF8B949E)
                    )
                }
            }
        }

        // Expandable custom RGB & Hex picker
        if (showCustomPicker) {
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0D1117))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RgbSliderRow(
                    label = "R",
                    value = red,
                    activeColor = Color(0xFFFF4D4F),
                    onValueChange = { newR ->
                        onColorSelected(MarqueeMath.composeArgb(newR, green, blue))
                    }
                )
                RgbSliderRow(
                    label = "G",
                    value = green,
                    activeColor = Color(0xFF00E676),
                    onValueChange = { newG ->
                        onColorSelected(MarqueeMath.composeArgb(red, newG, blue))
                    }
                )
                RgbSliderRow(
                    label = "B",
                    value = blue,
                    activeColor = Color(0xFF29B6F6),
                    onValueChange = { newB ->
                        onColorSelected(MarqueeMath.composeArgb(red, green, newB))
                    }
                )

                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { value ->
                        val sanitized = value.uppercase().take(7)
                        hexInput = sanitized
                        MarqueeMath.parseRgbHexOrNull(sanitized)?.let { parsed ->
                            onColorSelected(parsed)
                        }
                    },
                    label = { Text("十六进制色值 (#RRGGBB)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun RgbSliderRow(
    label: String,
    value: Int,
    activeColor: Color,
    onValueChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label $value",
            style = MaterialTheme.typography.labelMedium,
            color = activeColor,
            modifier = Modifier.width(48.dp)
        )
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = 0f..255f,
            colors = SliderDefaults.colors(
                thumbColor = activeColor,
                activeTrackColor = activeColor
            ),
            modifier = Modifier.weight(1f)
        )
    }
}
