package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BodyWeightEntry
import com.example.ui.WorkoutConsistencySummary
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.HotCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.OledBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoltLime
import com.example.ui.theme.VoltLimeDark
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WorkoutStreakHeatmapCard(
    consistency: WorkoutConsistencySummary,
    modifier: Modifier = Modifier
) {
    val weeks = remember(consistency.heatmapDays) {
        consistency.heatmapDays.chunked(7)
    }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("workout_streak_heatmap_card"),
        accentColor = VoltLime,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (consistency.activeWeeksStreak > 0) VoltLime else SolarAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.heatmap_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    NeonPillBadge(
                        text = "${consistency.activeWeeksStreak} wk",
                        accentColor = VoltLime
                    )
                    NeonPillBadge(
                        text = "${consistency.workoutsLast7Days}/7d",
                        accentColor = CyberCyan
                    )
                }
            }

            // Compact 12-week OLED heatmap grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(OledBlack.copy(alpha = 0.55f))
                    .border(1.dp, GlassBorderBright.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                weeks.forEach { weekDays ->
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        weekDays.forEach { cell ->
                            val cellColor = when {
                                cell.workoutCount >= 2 -> VoltLime
                                cell.workoutCount == 1 -> VoltLime.copy(alpha = 0.65f)
                                else -> GlassBorderBright.copy(alpha = 0.12f)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(cellColor)
                                    .then(
                                        if (cell.isToday) {
                                            Modifier.border(1.dp, CyberCyan, RoundedCornerShape(3.dp))
                                        } else {
                                            Modifier
                                        }
                                    )
                            )
                        }
                    }
                }
            }

            Text(
                text = "${consistency.totalWorkouts} afgeronde workouts • ${stringResource(R.string.heatmap_subtitle)}",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlate
            )
        }
    }
}

@Composable
fun BodyWeightTrackerCard(
    currentProfileWeightKg: Double,
    entries: List<BodyWeightEntry>,
    onLogWeight: (weightKg: Double, note: String) -> Unit,
    onDeleteEntry: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var weightInput by remember(currentProfileWeightKg) {
        mutableStateOf(formatWeight(entries.firstOrNull()?.weightKg ?: currentProfileWeightKg))
    }

    val chronological = remember(entries) { entries.sortedBy { it.recordedAt }.takeLast(14) }
    val latest = chronological.lastOrNull()
    val earliest = chronological.firstOrNull()
    val deltaKg = if (latest != null && earliest != null && chronological.size >= 2) {
        latest.weightKg - earliest.weightKg
    } else {
        null
    }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bodyweight_tracker_card"),
        accentColor = CyberCyan,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonitorWeight,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = stringResource(R.string.bodyweight_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                }

                if (deltaKg != null) {
                    val sign = if (deltaKg > 0.05) "+" else ""
                    val badgeColor = when {
                        deltaKg < -0.05 -> SafeEmerald
                        deltaKg > 0.05 -> SolarAmber
                        else -> CyberCyan
                    }
                    NeonPillBadge(
                        text = "$sign${String.format(Locale.US, "%.1f", deltaKg)} kg",
                        accentColor = badgeColor
                    )
                }
            }

            Text(
                text = stringResource(R.string.bodyweight_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MutedSlate
            )

            // Quick weigh-in row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { raw ->
                        val normalized = raw.replace(',', '.')
                        if (normalized.matches(Regex("^\\d{0,3}(\\.\\d?)?$"))) {
                            weightInput = normalized
                        }
                    },
                    label = { Text("Gewicht (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = gymBroTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bodyweight_log_input")
                )

                Button(
                    onClick = {
                        val parsed = weightInput.toDoubleOrNull()
                        if (parsed != null && parsed in 30.0..250.0) {
                            onLogWeight(parsed, "")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberCyan,
                        contentColor = VoltLimeDark
                    ),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("bodyweight_log_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.bodyweight_log_cta),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Neon OLED bodyweight chart when >= 2 points
            if (chronological.size >= 2) {
                val values = chronological.map { it.weightKg.toFloat() }
                val minVal = (values.minOrNull() ?: 0f) - 1f
                val maxVal = (values.maxOrNull() ?: 1f) + 1f
                val lineColor = CyberCyan
                val dotColor = VoltLime

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(106.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(OledBlack.copy(alpha = 0.55f))
                        .border(1.dp, GlassBorderBright.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                        .padding(10.dp)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val w = size.width
                        val h = size.height
                        val range = (maxVal - minVal).coerceAtLeast(0.5f)
                        val stepX = if (values.size > 1) w / (values.size - 1) else w

                        val pts = values.mapIndexed { idx, v ->
                            val x = idx * stepX
                            val norm = ((v - minVal) / range).coerceIn(0f, 1f)
                            val y = h - (norm * (h - 12f)) - 6f
                            Offset(x, y)
                        }

                        val linePath = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            pts.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        val fillPath = Path().apply {
                            addPath(linePath)
                            lineTo(pts.last().x, h)
                            lineTo(pts.first().x, h)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.0f))
                            )
                        )
                        drawPath(
                            path = linePath,
                            color = lineColor,
                            style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        pts.forEach { pt ->
                            drawCircle(color = dotColor, radius = 6f, center = pt)
                        }
                    }
                }
            }

            // Last 4 weigh-ins
            if (entries.isNotEmpty()) {
                val dateFmt = remember { SimpleDateFormat("dd MMM", Locale("nl", "NL")) }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    entries.take(4).forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(GlassSurfaceDark.copy(alpha = 0.55f))
                                .padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = dateFmt.format(Date(entry.recordedAt)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate
                            )
                            Text(
                                text = "${formatWeight(entry.weightKg)} kg",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PureWhite
                            )
                            IconButton(onClick = { onDeleteEntry(entry.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Meting verwijderen",
                                    tint = HotCrimson.copy(alpha = 0.8f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BackupRestoreCard(
    onExportJson: () -> Unit,
    onRestoreJson: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("backup_restore_card"),
        accentColor = SafeEmerald,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Backup,
                    contentDescription = null,
                    tint = SafeEmerald,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = stringResource(R.string.backup_section_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
            }
            Text(
                text = stringResource(R.string.backup_section_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MutedSlate
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onExportJson,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SafeEmerald.copy(alpha = 0.22f),
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("backup_export_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        tint = SafeEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.backup_export_cta),
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onRestoreJson,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("backup_restore_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restore,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.backup_restore_cta),
                        color = PureWhite,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
