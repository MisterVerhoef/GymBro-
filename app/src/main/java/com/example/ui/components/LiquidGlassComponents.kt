package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.luminance
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OledBlack
import com.example.ui.theme.PureOledBlack
import com.example.ui.theme.PureStageWhite
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VoltLime

/**
 * Pure OLED black canvas with subtle liquid-glass atmospheric light orbs
 * so translucent surfaces refract realistic neon highlights.
 */
@Composable
fun OledGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(OledBlack)
            .drawBehind {
                // Top-right Electric Volt ambient glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            VoltLime.copy(alpha = 0.10f),
                            VoltLime.copy(alpha = 0.02f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.08f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.88f, size.height * 0.08f)
                )
                // Mid-left Cyber Cyan ambient glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            CyberCyan.copy(alpha = 0.09f),
                            CyberCyan.copy(alpha = 0.015f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.08f, size.height * 0.42f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.08f, size.height * 0.42f)
                )
                // Bottom-right Electric Indigo ambient glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ElectricIndigo.copy(alpha = 0.11f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.82f, size.height * 0.86f),
                        radius = size.width * 0.68f
                    ),
                    radius = size.width * 0.68f,
                    center = Offset(size.width * 0.82f, size.height * 0.86f)
                )
            },
        content = content
    )
}

/**
 * Translucent liquid-glass container with specular diagonal edge refraction
 * and optional neon accent rim glow.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    cornerRadius: Dp = 18.dp,
    contentPadding: PaddingValues = PaddingValues(13.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val surfaceBrush = Brush.linearGradient(
        colors = listOf(
            (accentColor ?: PureWhite).copy(alpha = if (accentColor != null) 0.12f else 0.09f),
            GlassSurfaceElevated.copy(alpha = 0.74f),
            GlassSurfaceDark.copy(alpha = 0.86f)
        ),
        start = Offset(0f, 0f),
        end = Offset(700f, 700f)
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            (accentColor ?: GlassBorderBright).copy(alpha = if (accentColor != null) 0.55f else 0.34f),
            GlassBorderSubtle,
            (accentColor ?: CyberCyan).copy(alpha = 0.18f)
        ),
        start = Offset(0f, 0f),
        end = Offset(600f, 600f)
    )

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = accentColor ?: VoltLime),
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(surfaceBrush)
            .border(BorderStroke(1.dp, borderBrush), shape)
            .then(clickModifier)
            .padding(contentPadding),
        content = content
    )
}

/**
 * High-contrast neon pill badge for muscle groups, equipment variations, and risk alerts.
 */
@Composable
fun NeonPillBadge(
    text: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    filled: Boolean = false
) {
    val shape = RoundedCornerShape(50)
    val bgColor = if (filled) accentColor else accentColor.copy(alpha = 0.14f)
    val filledTextColor = if (accentColor.luminance() > 0.42f) PureOledBlack else PureStageWhite
    val textColor = if (filled) filledTextColor else accentColor
    val borderColor = if (filled) accentColor else accentColor.copy(alpha = 0.45f)

    Row(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1
        )
    }
}

/**
 * Selectable Liquid Glass filter / variation chip with >= 48dp accessible touch target.
 */
@Composable
fun LiquidGlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = VoltLime,
    leadingIcon: ImageVector? = null
) {
    val shape = RoundedCornerShape(50)
    val bgBrush = if (selected) {
        Brush.horizontalGradient(
            listOf(accentColor, accentColor.copy(alpha = 0.85f))
        )
    } else {
        Brush.horizontalGradient(
            listOf(
                PureWhite.copy(alpha = 0.08f),
                GlassSurfaceDark.copy(alpha = 0.82f)
            )
        )
    }
    val borderColor = if (selected) accentColor else GlassBorderBright.copy(alpha = 0.25f)
    val selectedTextColor = if (accentColor.luminance() > 0.42f) PureOledBlack else PureStageWhite
    val contentColor = if (selected) selectedTextColor else PureWhite

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(bgBrush)
            .border(1.dp, borderColor, shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = accentColor),
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1
        )
    }
}

/**
 * Precision numeric stepper for sets, reps, weight (kg), and rest time (seconds).
 */
@Composable
fun MetricStepper(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    accentColor: Color = CyberCyan,
    testTagPrefix: String = "stepper",
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.08f))
                        .border(1.dp, GlassBorderBright.copy(alpha = 0.28f), CircleShape)
                        .testTag("${testTagPrefix}_minus")
                        .clickable(onClick = onDecrement),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Verlaag $label",
                        tint = PureWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = valueText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = accentColor,
                    modifier = Modifier.defaultMinSize(minWidth = 54.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.2f))
                        .border(1.dp, accentColor.copy(alpha = 0.6f), CircleShape)
                        .testTag("${testTagPrefix}_plus")
                        .clickable(onClick = onIncrement),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Verhoog $label",
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
