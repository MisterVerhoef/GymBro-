package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CompletedWorkoutReport
import com.example.ui.GymBroAnalytics
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.HotCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.OledBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoltLime
import com.example.ui.theme.VoltLimeDark
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BarbellPlateAnd1RmSheet(
    initialWeightKg: Double,
    initialReps: Int,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var weightKg by remember(initialWeightKg) { mutableDoubleStateOf(initialWeightKg.coerceAtLeast(20.0)) }
    var reps by remember(initialReps) { mutableIntStateOf(initialReps.coerceIn(1, 30)) }
    var barWeightKg by remember { mutableDoubleStateOf(20.0) }

    val breakdown = remember(weightKg, barWeightKg) {
        GymBroAnalytics.calculateBarbellPlates(targetWeightKg = weightKg, barWeightKg = barWeightKg)
    }
    val est1Rm = remember(weightKg, reps) {
        GymBroAnalytics.calculateEstimated1Rm(weightKg, reps)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlassSurfaceElevated,
        contentColor = PureWhite,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                        imageVector = Icons.Rounded.FitnessCenter,
                        contentDescription = null,
                        tint = VoltLime,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.plate_calc_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_plate_calc_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.timer_close),
                        tint = MutedSlate
                    )
                }
            }

            // Target weight + reps steppers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricStepper(
                    label = "Gewicht (kg)",
                    valueText = formatWeight(weightKg),
                    onDecrement = { weightKg = (weightKg - 2.5).coerceAtLeast(0.0) },
                    onIncrement = { weightKg = (weightKg + 2.5).coerceAtMost(400.0) },
                    accentColor = VoltLime,
                    testTagPrefix = "plate_weight",
                    modifier = Modifier.weight(1f)
                )
                MetricStepper(
                    label = "Reps",
                    valueText = "$reps",
                    onDecrement = { reps = (reps - 1).coerceAtLeast(1) },
                    onIncrement = { reps = (reps + 1).coerceAtMost(30) },
                    accentColor = CyberCyan,
                    testTagPrefix = "plate_reps",
                    modifier = Modifier.weight(1f)
                )
            }

            // Bar weight selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.plate_calc_bar_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedSlate
                )
                listOf(20.0, 15.0, 10.0).forEach { bar ->
                    LiquidGlassChip(
                        label = "${bar.toInt()} kg",
                        selected = barWeightKg == bar,
                        accentColor = CyberCyan,
                        onClick = { barWeightKg = bar }
                    )
                }
            }

            // Visual Barbell Sleeve + Plates Breakdown
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(OledBlack.copy(alpha = 0.6f))
                    .border(1.dp, VoltLime.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.plate_calc_per_side),
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberCyan
                    )
                    Text(
                        text = "Totaal: ${formatWeight(breakdown.achievedWeightKg)} kg",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = VoltLime
                    )
                }

                // Visual symmetric barbell diagram
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Left plates (outer -> inner)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        breakdown.platesPerSide.reversed().forEach { plate ->
                            BarbellPlateVisual(plateKg = plate)
                        }
                    }

                    // Bar collar + shaft + collar
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(16.dp)
                            .background(MutedSlate, RoundedCornerShape(2.dp))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(MutedSlate, PureWhite.copy(alpha = 0.85f), MutedSlate)
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(16.dp)
                            .background(MutedSlate, RoundedCornerShape(2.dp))
                    )

                    // Right plates (inner -> outer)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        breakdown.platesPerSide.forEach { plate ->
                            BarbellPlateVisual(plateKg = plate)
                        }
                    }
                }

                if (breakdown.platesPerSide.isEmpty()) {
                    Text(
                        text = "Alleen de stang (${barWeightKg.toInt()} kg) — geen losse schijven nodig.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                } else {
                    val grouped = breakdown.platesPerSide.groupingBy { it }.eachCount()
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        grouped.forEach { (plate, count) ->
                            NeonPillBadge(
                                text = "${count}× ${formatWeight(plate)} kg",
                                accentColor = plateColor(plate)
                            )
                        }
                    }
                }
            }

            // Estimated 1RM (Epley) + Rep Max Table
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(GlassSurfaceDark.copy(alpha = 0.72f))
                    .border(1.dp, CyberCyan.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.plate_calc_1rm_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Text(
                        text = "${formatWeight(est1Rm)} kg",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = VoltLime
                    )
                }

                val repPercentages = listOf(
                    "3RM" to 0.93,
                    "5RM" to 0.87,
                    "8RM" to 0.80,
                    "10RM" to 0.75,
                    "12RM" to 0.70
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    repPercentages.forEach { (label, pct) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate
                            )
                            Text(
                                text = "${(est1Rm * pct).toInt()} kg",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = CyberCyan
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BarbellPlateVisual(plateKg: Double) {
    val heightDp = when {
        plateKg >= 20.0 -> 58.dp
        plateKg >= 15.0 -> 50.dp
        plateKg >= 10.0 -> 44.dp
        plateKg >= 5.0 -> 36.dp
        plateKg >= 2.5 -> 28.dp
        else -> 22.dp
    }
    val widthDp = when {
        plateKg >= 20.0 -> 11.dp
        plateKg >= 10.0 -> 9.dp
        else -> 7.dp
    }
    val color = plateColor(plateKg)
    Box(
        modifier = Modifier
            .width(widthDp)
            .height(heightDp)
            .clip(RoundedCornerShape(3.dp))
            .background(color)
            .border(0.8.dp, Color.Black.copy(alpha = 0.4f), RoundedCornerShape(3.dp))
    )
}

private fun plateColor(plateKg: Double): Color = when {
    plateKg >= 25.0 -> HotCrimson
    plateKg >= 20.0 -> CyberCyan
    plateKg >= 15.0 -> SolarAmber
    plateKg >= 10.0 -> SafeEmerald
    plateKg >= 5.0 -> ElectricIndigo
    else -> VoltLime
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostWorkoutSummarySheet(
    report: CompletedWorkoutReport,
    onAskAiDebrief: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val mins = (report.durationSeconds / 60).coerceAtLeast(1)
    val secs = report.durationSeconds % 60
    val durationLabel = String.format(Locale.US, "%d:%02d", mins, secs)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlassSurfaceElevated,
        contentColor = PureWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(VoltLime.copy(alpha = 0.3f), CyberCyan.copy(alpha = 0.3f)))
                        )
                        .border(1.5.dp, VoltLime, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = VoltLime,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.workout_summary_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Text(
                        text = report.planName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberCyan
                    )
                }
            }

            // Key session KPIs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(OledBlack.copy(alpha = 0.55f))
                    .border(1.dp, GlassBorderBright.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                    .padding(vertical = 12.dp, horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryStatColumn("Duur", durationLabel, CyberCyan)
                SummaryStatColumn("Werksets", "${report.workingSets}", VoltLime)
                SummaryStatColumn("Volume", "${report.totalVolumeKg.toInt()} kg", PureWhite)
            }

            if (report.warmupSets > 0) {
                Text(
                    text = "+ ${report.warmupSets} warm-up set${if (report.warmupSets == 1) "" else "s"} apart bijgehouden",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlate
                )
            }

            if (report.brokenPrs.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.workout_summary_new_prs),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = VoltLime
                    )
                    report.brokenPrs.forEach { pr ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(VoltLime.copy(alpha = 0.12f))
                                .border(1.dp, VoltLime.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pr.exerciseName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                                Text(
                                    text = if (pr.previousBestKg > 0.0) {
                                        "${formatWeight(pr.previousBestKg)} kg → ${formatWeight(pr.newWeightKg)} kg"
                                    } else {
                                        "Eerste PR: ${formatWeight(pr.newWeightKg)} kg"
                                    },
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    color = VoltLime
                                )
                            }
                            NeonPillBadge(
                                text = "e1RM ${formatWeight(pr.newEstimated1RmKg)} kg",
                                accentColor = CyberCyan
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onAskAiDebrief,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = VoltLimeDark
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("workout_summary_ai_debrief_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.workout_summary_ai_debrief),
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("workout_summary_close_button")
            ) {
                Text(
                    text = stringResource(R.string.workout_summary_done),
                    color = PureWhite,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun SummaryStatColumn(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedSlate
        )
    }
}
