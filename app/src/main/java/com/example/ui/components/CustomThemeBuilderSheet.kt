package com.example.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CustomThemeBase
import com.example.ui.theme.CustomThemeColors
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.GymBroPalette
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PureOledBlack
import com.example.ui.theme.PureStageWhite
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VoltLime
import java.util.Locale
import kotlin.random.Random

private enum class ColorSlot(val labelRes: Int) {
    PRIMARY(R.string.custom_theme_slot_primary),
    SECONDARY(R.string.custom_theme_slot_secondary),
    TERTIARY(R.string.custom_theme_slot_tertiary)
}

private val curatedSwatches: List<Color> = listOf(
    Color(0xFFCCFF00), // Volt Lime
    Color(0xFF00FF9D), // Neon Mint
    Color(0xFF00F5D4), // Cyber Cyan
    Color(0xFF00D2FF), // Electric Sky
    Color(0xFF2979FF), // Cobalt Pulse
    Color(0xFF7B61FF), // Electric Indigo
    Color(0xFFC026D3), // Neon Orchid
    Color(0xFFFF2E93), // Hot Magenta
    Color(0xFFFF2E54), // Magma Crimson
    Color(0xFFFF6B00), // Solar Blaze
    Color(0xFFFFB300), // Amber Glow
    Color(0xFFFFE135), // Champion Gold
    Color(0xFF10B981), // Emerald Peak
    Color(0xFF06B6D4), // Glacial Teal
    Color(0xFFF43F5E), // Coral Punch
    Color(0xFFFFFFFF)  // Pure Frost
)

private fun colorToHex(argb: Int): String {
    return String.format(Locale.US, "#%06X", argb and 0xFFFFFF)
}

private fun parseHexColor(input: String): Int? {
    val cleaned = input.trim().removePrefix("#").uppercase(Locale.US)
    if (cleaned.length != 6 || !cleaned.all { it in '0'..'9' || it in 'A'..'F' }) return null
    val rgb = cleaned.toIntOrNull(16) ?: return null
    return (0xFF shl 24) or rgb
}

private fun argbToHsv(argb: Int): FloatArray {
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(argb, hsv)
    return hsv
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomThemeBuilderSheet(
    initialColors: CustomThemeColors,
    onDismiss: () -> Unit,
    onApply: (CustomThemeColors) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var baseStyle by remember { mutableStateOf(initialColors.baseStyle) }
    var primaryArgb by remember { mutableIntStateOf(initialColors.primaryArgb) }
    var secondaryArgb by remember { mutableIntStateOf(initialColors.secondaryArgb) }
    var tertiaryArgb by remember { mutableIntStateOf(initialColors.tertiaryArgb) }
    var activeSlot by remember { mutableStateOf(ColorSlot.PRIMARY) }

    fun activeArgbFor(slot: ColorSlot): Int = when (slot) {
        ColorSlot.PRIMARY -> primaryArgb
        ColorSlot.SECONDARY -> secondaryArgb
        ColorSlot.TERTIARY -> tertiaryArgb
    }

    val initialHsv = remember { argbToHsv(initialColors.primaryArgb) }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember { mutableFloatStateOf(initialHsv[1]) }
    var value by remember { mutableFloatStateOf(initialHsv[2].coerceAtLeast(0.25f)) }
    var hexInput by remember { mutableStateOf(colorToHex(initialColors.primaryArgb)) }

    fun syncControlsFromArgb(argb: Int) {
        val hsv = argbToHsv(argb)
        hue = hsv[0]
        saturation = hsv[1]
        value = hsv[2].coerceAtLeast(0.2f)
        hexInput = colorToHex(argb)
    }

    fun updateActiveColor(argb: Int, updateControls: Boolean = true) {
        when (activeSlot) {
            ColorSlot.PRIMARY -> primaryArgb = argb
            ColorSlot.SECONDARY -> secondaryArgb = argb
            ColorSlot.TERTIARY -> tertiaryArgb = argb
        }
        if (updateControls) {
            syncControlsFromArgb(argb)
        } else {
            hexInput = colorToHex(argb)
        }
    }

    fun updateFromHsv(newH: Float, newS: Float, newV: Float) {
        hue = newH
        saturation = newS
        value = newV
        val argb = AndroidColor.HSVToColor(floatArrayOf(newH, newS, newV))
        updateActiveColor(argb, updateControls = false)
    }

    val draftColors = CustomThemeColors(
        baseStyle = baseStyle,
        primaryArgb = primaryArgb,
        secondaryArgb = secondaryArgb,
        tertiaryArgb = tertiaryArgb
    )
    val previewPalette = remember(draftColors) { draftColors.toPalette() }
    val activeColor = Color(activeArgbFor(activeSlot))

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlassSurfaceDark,
        contentColor = PureWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.ColorLens,
                        contentDescription = null,
                        tint = previewPalette.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.custom_theme_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite
                        )
                        Text(
                            text = stringResource(R.string.custom_theme_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(48.dp, 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.timer_close),
                        tint = PureWhite
                    )
                }
            }

            // Live Miniature App Preview
            CustomThemeLivePreview(palette = previewPalette)

            // Base style selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.custom_theme_base_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomThemeBase.entries.forEach { style ->
                        LiquidGlassChip(
                            label = style.displayName,
                            selected = baseStyle == style,
                            accentColor = previewPalette.primary,
                            onClick = { baseStyle = style },
                            modifier = Modifier.testTag("custom_base_${style.name}")
                        )
                    }
                }
            }

            // 3 Color Slot Tabs (Primary, Secondary, Tertiary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ColorSlot.entries.forEach { slot ->
                    val slotColor = Color(activeArgbFor(slot))
                    val selected = activeSlot == slot
                    val shape = RoundedCornerShape(16.dp)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(shape)
                            .background(
                                if (selected) slotColor.copy(alpha = 0.22f)
                                else PureWhite.copy(alpha = 0.06f)
                            )
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) slotColor else GlassBorderBright.copy(alpha = 0.25f),
                                shape = shape
                            )
                            .testTag("custom_slot_${slot.name}")
                            .clickable {
                                activeSlot = slot
                                syncControlsFromArgb(activeArgbFor(slot))
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(slotColor)
                                .border(1.dp, PureWhite.copy(alpha = 0.35f), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(slot.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = PureWhite,
                            maxLines = 1
                        )
                    }
                }
            }

            // Curated quick swatches grid (16 vivid colors)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                curatedSwatches.chunked(8).forEach { rowColors ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        rowColors.forEach { swatch ->
                            val swatchArgb = swatch.toArgb()
                            val isChosen = (swatchArgb and 0xFFFFFF) == (activeArgbFor(activeSlot) and 0xFFFFFF)
                            val checkColor = if (swatch.luminance() > 0.42f) PureOledBlack else PureStageWhite
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(
                                        width = if (isChosen) 2.5.dp else 1.dp,
                                        color = if (isChosen) PureWhite else PureWhite.copy(alpha = 0.22f),
                                        shape = CircleShape
                                    )
                                    .testTag("custom_swatch_${colorToHex(swatchArgb).removePrefix("#")}")
                                    .clickable { updateActiveColor(swatchArgb) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isChosen) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = checkColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Rainbow Hue, Saturation, Brightness Sliders
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = activeColor,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Hue slider with rainbow track preview
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tint (Hue)", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                        Text(
                            text = "${hue.toInt()}°",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = activeColor
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFFF0000),
                                        Color(0xFFFFFF00),
                                        Color(0xFF00FF00),
                                        Color(0xFF00FFFF),
                                        Color(0xFF0000FF),
                                        Color(0xFFFF00FF),
                                        Color(0xFFFF0000)
                                    )
                                )
                            )
                    )
                    Slider(
                        value = hue,
                        onValueChange = { updateFromHsv(it, saturation, value) },
                        valueRange = 0f..360f,
                        colors = SliderDefaults.colors(
                            thumbColor = activeColor,
                            activeTrackColor = activeColor,
                            inactiveTrackColor = GlassBorderBright.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.testTag("custom_hue_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Verzadiging", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                        Text(
                            text = "${(saturation * 100).toInt()}%",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = activeColor
                        )
                    }
                    Slider(
                        value = saturation,
                        onValueChange = { updateFromHsv(hue, it, value) },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = activeColor,
                            activeTrackColor = activeColor,
                            inactiveTrackColor = GlassBorderBright.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.testTag("custom_sat_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Helderheid", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                        Text(
                            text = "${(value * 100).toInt()}%",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = activeColor
                        )
                    }
                    Slider(
                        value = value,
                        onValueChange = { updateFromHsv(hue, saturation, it) },
                        valueRange = 0.2f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = activeColor,
                            activeTrackColor = activeColor,
                            inactiveTrackColor = GlassBorderBright.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.testTag("custom_val_slider")
                    )
                }
            }

            // Hex input + Random Inspiration button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        val cleaned = raw.uppercase(Locale.US).filter {
                            it == '#' || it in '0'..'9' || it in 'A'..'F'
                        }.take(7)
                        hexInput = cleaned
                        parseHexColor(cleaned)?.let { parsedArgb ->
                            val hsv = argbToHsv(parsedArgb)
                            hue = hsv[0]
                            saturation = hsv[1]
                            value = hsv[2].coerceAtLeast(0.2f)
                            when (activeSlot) {
                                ColorSlot.PRIMARY -> primaryArgb = parsedArgb
                                ColorSlot.SECONDARY -> secondaryArgb = parsedArgb
                                ColorSlot.TERTIARY -> tertiaryArgb = parsedArgb
                            }
                        }
                    },
                    label = { Text(stringResource(R.string.custom_theme_hex_label)) },
                    singleLine = true,
                    colors = gymBroTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("custom_hex_input")
                )

                OutlinedButton(
                    onClick = {
                        val baseHue = Random.nextFloat() * 360f
                        val p = AndroidColor.HSVToColor(floatArrayOf(baseHue, 0.92f, 1.0f))
                        val s = AndroidColor.HSVToColor(floatArrayOf((baseHue + 55f) % 360f, 0.88f, 0.98f))
                        val t = AndroidColor.HSVToColor(floatArrayOf((baseHue + 145f) % 360f, 0.85f, 0.95f))
                        primaryArgb = p
                        secondaryArgb = s
                        tertiaryArgb = t
                        syncControlsFromArgb(activeArgbFor(activeSlot))
                    },
                    border = BorderStroke(1.dp, previewPalette.secondary.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.85f)
                        .height(54.dp)
                        .testTag("custom_shuffle_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = null,
                        tint = previewPalette.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Mix", color = previewPalette.secondary, fontWeight = FontWeight.Bold)
                }
            }

            // Apply Custom Theme CTA
            Button(
                onClick = { onApply(draftColors) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = previewPalette.primary,
                    contentColor = previewPalette.onPrimary
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("apply_custom_theme_button")
            ) {
                Icon(imageVector = Icons.Rounded.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.custom_theme_apply_button),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CustomThemeLivePreview(palette: GymBroPalette) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        palette.background,
                        palette.glassSurfaceDark,
                        palette.backgroundElevated
                    )
                )
            )
            .border(
                1.5.dp,
                Brush.linearGradient(
                    listOf(
                        palette.primary.copy(alpha = 0.7f),
                        palette.secondary.copy(alpha = 0.5f),
                        palette.tertiary.copy(alpha = 0.6f)
                    )
                ),
                shape
            )
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "GYM",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.onSurface
                    )
                    Text(
                        text = "BRO",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.primary
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.secondary.copy(alpha = 0.18f))
                        .border(1.dp, palette.secondary.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = palette.secondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.custom_theme_preview_label),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.secondary
                    )
                }
            }

            // Preview card strip + primary pill button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.glassSurfaceElevated)
                    .border(1.dp, palette.glassBorderBright.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Push Day A",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.onSurface
                    )
                    Text(
                        text = "4 sets • 10 reps • 80 kg",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = palette.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.primary)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Start",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.onPrimary
                    )
                }
            }

            // Neon gradient accent bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(palette.primary, palette.secondary, palette.tertiary)
                        )
                    )
            )
        }
    }
}
