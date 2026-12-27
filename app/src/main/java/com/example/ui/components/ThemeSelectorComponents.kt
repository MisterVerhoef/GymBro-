package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.GymBroThemePreset
import com.example.ui.theme.GymBroThemeState
import com.example.ui.theme.PureOledBlack
import com.example.ui.theme.PureStageWhite
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VoltLime

@Composable
fun ThemeSelectorCard(
    themeState: GymBroThemeState,
    onSelectTheme: (GymBroThemePreset) -> Unit,
    onOpenCustomBuilder: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("theme_selector_card"),
        accentColor = VoltLime,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = VoltLime,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.theme_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                }
                NeonPillBadge(
                    text = themeState.activeDisplayName,
                    accentColor = CyberCyan
                )
            }

            Text(
                text = stringResource(R.string.theme_section_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ThemePresetGrid(
                themeState = themeState,
                onSelectTheme = onSelectTheme,
                onOpenCustomBuilder = onOpenCustomBuilder
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSelectorBottomSheet(
    themeState: GymBroThemeState,
    onDismiss: () -> Unit,
    onSelectTheme: (GymBroThemePreset) -> Unit,
    onOpenCustomBuilder: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = VoltLime,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.theme_picker_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite
                    )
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

            Text(
                text = stringResource(R.string.theme_section_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ThemePresetGrid(
                themeState = themeState,
                onSelectTheme = onSelectTheme,
                onOpenCustomBuilder = onOpenCustomBuilder
            )
        }
    }
}

@Composable
fun ThemePresetGrid(
    themeState: GymBroThemeState,
    onSelectTheme: (GymBroThemePreset) -> Unit,
    onOpenCustomBuilder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = remember { GymBroThemePreset.builtInPresets.chunked(2) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { rowPresets ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowPresets.forEach { preset ->
                    ThemePresetTile(
                        preset = preset,
                        selected = preset == themeState.preset,
                        onClick = { onSelectTheme(preset) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowPresets.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Dedicated Custom Color Palette Tile
        CustomPaletteTile(
            themeState = themeState,
            onActivateCustom = { onSelectTheme(GymBroThemePreset.CUSTOM) },
            onOpenBuilder = onOpenCustomBuilder
        )
    }
}

@Composable
private fun CustomPaletteTile(
    themeState: GymBroThemeState,
    onActivateCustom: () -> Unit,
    onOpenBuilder: () -> Unit
) {
    val p = remember(themeState.customColors) { themeState.customColors.toPalette() }
    val selected = themeState.preset == GymBroThemePreset.CUSTOM
    val shape = RoundedCornerShape(18.dp)
    val borderColor = if (selected) p.primary else p.glassBorderBright.copy(alpha = 0.4f)
    val checkTint = if (p.primary.luminance() > 0.42f) PureOledBlack else PureStageWhite

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(p.background, p.glassSurfaceDark, p.glassSurfaceElevated)
                )
            )
            .border(if (selected) 2.dp else 1.dp, borderColor, shape)
            .testTag("theme_card_CUSTOM")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = p.primary),
                onClick = {
                    if (selected) onOpenBuilder() else onActivateCustom()
                }
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(p.primary)
                        .border(1.dp, p.onSurface.copy(alpha = 0.3f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(p.secondary)
                )
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(p.tertiary)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = stringResource(R.string.custom_theme_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = p.onSurface
                    )
                    Text(
                        text = "${themeState.customColors.baseStyle.displayName} • Eigen kleuren",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = p.onSurfaceVariant
                    )
                }
            }

            if (selected) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(p.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = checkTint,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(p.primary, p.secondary, p.tertiary)))
        )

        OutlinedButton(
            onClick = onOpenBuilder,
            border = BorderStroke(1.dp, p.primary.copy(alpha = 0.7f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = p.primary.copy(alpha = 0.14f),
                contentColor = p.primary
            ),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 44.dp)
                .testTag("open_custom_theme_builder_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.custom_theme_edit_button),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ThemePresetTile(
    preset: GymBroThemePreset,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = preset.palette
    val shape = RoundedCornerShape(18.dp)
    val borderColor = if (selected) p.primary else p.glassBorderBright.copy(alpha = 0.35f)
    val borderWidth = if (selected) 2.dp else 1.dp
    val checkTint = if (p.primary.luminance() > 0.42f) PureOledBlack else PureStageWhite

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 112.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        p.background,
                        p.glassSurfaceDark,
                        p.glassSurfaceElevated
                    )
                )
            )
            .border(borderWidth, borderColor, shape)
            .testTag("theme_card_${preset.name}")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = p.primary),
                onClick = onClick
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(p.primary)
                        .border(1.dp, p.onSurface.copy(alpha = 0.25f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(p.secondary)
                )
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(p.tertiary)
                )
            }

            if (selected) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(p.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = checkTint,
                        modifier = Modifier.size(14.dp)
                    )
                }
            } else {
                Text(
                    text = preset.badgeLabel,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.secondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(p.secondary.copy(alpha = 0.16f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        listOf(p.primary, p.secondary, p.tertiary)
                    )
                )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = preset.displayName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = p.onSurface,
                maxLines = 1
            )
            Text(
                text = preset.subtitle,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = p.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
