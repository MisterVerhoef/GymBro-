package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ExerciseProgressStats
import com.example.data.model.MuscleGroup
import com.example.data.model.WorkoutSessionSummary
import com.example.ui.MuscleVolumeSummary
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.HotCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OledBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoltLime
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ExerciseProgressChartCard(
    stats: ExerciseProgressStats,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("exercise_progress_card"),
        accentColor = VoltLime,
        cornerRadius = 22.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = VoltLime,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.progress_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
            }

            if (stats.totalLoggedSets == 0) {
                Text(
                    text = stringResource(R.string.progress_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(OledBlack.copy(alpha = 0.45f))
                        .border(1.dp, GlassBorderBright.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProgressStatPill(
                        label = stringResource(R.string.progress_pr_label),
                        value = if (stats.personalRecordKg == 0.0) "BW" else "${formatWeight(stats.personalRecordKg)} kg",
                        color = VoltLime
                    )
                    if (stats.bestEstimated1RmKg > 0.0) {
                        ProgressStatPill(
                            label = "e1RM",
                            value = "${formatWeight(stats.bestEstimated1RmKg)} kg",
                            color = SafeEmerald
                        )
                    }
                    ProgressStatPill(
                        label = stringResource(R.string.progress_best_vol_label),
                        value = "${stats.bestSetVolumeKg.toInt()} kg",
                        color = CyberCyan
                    )
                    ProgressStatPill(
                        label = stringResource(R.string.progress_sets_logged_label),
                        value = "${stats.totalLoggedSets}",
                        color = PureWhite
                    )
                }

                // Neon OLED line/area progression chart
                val points = stats.historyPoints.takeLast(14)
                if (points.size >= 2) {
                    val values = points.map {
                        if (it.weightKg > 0.0) it.weightKg.toFloat() else it.reps.toFloat()
                    }
                    val minVal = (values.minOrNull() ?: 0f) * 0.9f
                    val maxVal = (values.maxOrNull() ?: 1f).coerceAtLeast(minVal + 1f)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(128.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(OledBlack.copy(alpha = 0.55f))
                            .border(1.dp, CyberCyan.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxWidth().height(104.dp)) {
                            val stepX = size.width / (values.size - 1).coerceAtLeast(1)
                            val coords = values.mapIndexed { idx, value ->
                                val norm = ((value - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
                                Offset(
                                    x = idx * stepX,
                                    y = size.height - norm * (size.height - 16f) - 8f
                                )
                            }

                            // Horizontal subtle reference lines
                            for (i in 0..2) {
                                val y = size.height * (i / 2f)
                                drawLine(
                                    color = PureWhite.copy(alpha = 0.08f),
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1f
                                )
                            }

                            val areaPath = Path().apply {
                                moveTo(coords.first().x, size.height)
                                coords.forEach { lineTo(it.x, it.y) }
                                lineTo(coords.last().x, size.height)
                                close()
                            }
                            drawPath(
                                path = areaPath,
                                brush = Brush.verticalGradient(
                                    listOf(VoltLime.copy(alpha = 0.30f), Color.Transparent)
                                )
                            )

                            val linePath = Path().apply {
                                moveTo(coords.first().x, coords.first().y)
                                coords.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(
                                path = linePath,
                                color = VoltLime,
                                style = Stroke(
                                    width = 3.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )

                            coords.forEach { pt ->
                                drawCircle(color = OledBlack, radius = 5.dp.toPx(), center = pt)
                                drawCircle(color = CyberCyan, radius = 3.2.dp.toPx(), center = pt)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressStatPill(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun WeeklyMuscleVolumeCard(
    volumes: List<MuscleVolumeSummary>,
    onSelectMuscle: (MuscleGroup) -> Unit,
    modifier: Modifier = Modifier
) {
    val hasUnderloadedFocus = volumes.any { it.needsMoreVolume }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("weekly_volume_balance_card"),
        accentColor = if (hasUnderloadedFocus) SolarAmber else CyberCyan,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.BarChart,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.volume_balance_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = VoltLime,
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = stringResource(R.string.volume_balance_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (hasUnderloadedFocus) {
                NeonPillBadge(
                    text = stringResource(R.string.volume_focus_low_hint),
                    accentColor = SolarAmber,
                    icon = Icons.Rounded.AutoAwesome
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                volumes.forEach { item ->
                    val barColor = when {
                        item.isFocusMuscle && item.needsMoreVolume -> SolarAmber
                        item.isFocusMuscle -> VoltLime
                        item.plannedSets >= item.targetSets -> SafeEmerald
                        else -> CyberCyan
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectMuscle(item.muscle) }
                            .testTag("volume_row_${item.muscle.name}")
                            .padding(vertical = 2.dp, horizontal = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (item.isFocusMuscle) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = VoltLime,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = item.muscle.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (item.isFocusMuscle) VoltLime else PureWhite
                                )
                            }
                            Text(
                                text = "${item.plannedSets} / ${item.targetSets} sets",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = barColor
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50))
                                .background(PureWhite.copy(alpha = 0.08f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(item.progress.coerceAtLeast(if (item.plannedSets > 0) 0.05f else 0f))
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(barColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecentWorkoutsCard(
    sessions: List<WorkoutSessionSummary>,
    onDeleteSession: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("dd MMM • HH:mm", Locale.forLanguageTag("nl-NL"))

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("recent_workouts_card"),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = VoltLime,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.workout_history_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                }
                NeonPillBadge(
                    text = "${sessions.size} sessies",
                    accentColor = CyberCyan
                )
            }

            if (sessions.isEmpty()) {
                Text(
                    text = stringResource(R.string.workout_history_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                sessions.take(5).forEach { session ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(OledBlack.copy(alpha = 0.45f))
                            .border(1.dp, GlassBorderBright.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                            .padding(start = 10.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.planName,
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                maxLines = 1
                            )
                            Text(
                                text = "${dateFormat.format(Date(session.completedAt))} • ${session.durationMinutes} min",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "${session.totalCompletedSets} sets",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VoltLime
                                )
                                Text(
                                    text = "${session.totalVolumeKg.toInt()} kg volume",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan
                                )
                            }
                        }

                        IconButton(
                            onClick = { onDeleteSession(session.id) },
                            modifier = Modifier
                                .defaultMinSize(48.dp, 48.dp)
                                .testTag("delete_session_${session.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.plans_delete),
                                tint = HotCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
