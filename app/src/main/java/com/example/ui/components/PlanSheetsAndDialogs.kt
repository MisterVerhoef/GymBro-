package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.EquipmentVariation
import com.example.data.model.Exercise
import com.example.data.model.Weekday
import com.example.data.model.WorkoutPlanWithItems
import com.example.ui.RestTimerState
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.HotCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OledBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.VoltLime
import com.example.ui.theme.VoltLimeDark
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlanEditorDialog(
    title: String,
    initialName: String = "",
    initialGoal: String = "",
    initialScheduledDays: Set<Weekday> = emptySet(),
    onDismiss: () -> Unit,
    onSave: (String, String, Set<Weekday>) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var goal by remember { mutableStateOf(initialGoal) }
    var selectedDays by remember { mutableStateOf(initialScheduledDays) }
    val isValid = name.trim().isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlassSurfaceDark,
        titleContentColor = PureWhite,
        textContentColor = PureWhite,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.plans_name_label)) },
                    placeholder = { Text(stringResource(R.string.plans_name_placeholder)) },
                    singleLine = true,
                    colors = gymBroTextFieldColors(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plan_name_input")
                )
                OutlinedTextField(
                    value = goal,
                    onValueChange = { goal = it },
                    label = { Text(stringResource(R.string.plans_goal_label)) },
                    placeholder = { Text(stringResource(R.string.plans_goal_placeholder)) },
                    singleLine = true,
                    colors = gymBroTextFieldColors(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plan_goal_input")
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.plans_weekdays_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Weekday.entries.forEach { day ->
                            val isChosen = day in selectedDays
                            LiquidGlassChip(
                                label = day.shortLabel,
                                selected = isChosen,
                                accentColor = VoltLime,
                                onClick = {
                                    selectedDays = if (isChosen) selectedDays - day else selectedDays + day
                                },
                                modifier = Modifier.testTag("plan_weekday_${day.name}")
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.trim(), goal.trim(), selectedDays) },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = VoltLimeDark
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("save_plan_button")
            ) {
                Text(stringResource(R.string.plans_save), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(stringResource(R.string.plans_cancel), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
fun DeletePlanConfirmDialog(
    planName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlassSurfaceDark,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(R.string.plans_delete_confirm_title),
                color = PureWhite,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = "\"$planName\" — ${stringResource(R.string.plans_delete_confirm_body)}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = HotCrimson,
                    contentColor = PureWhite
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("confirm_delete_plan")
            ) {
                Text(stringResource(R.string.plans_delete), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(stringResource(R.string.plans_cancel), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseConfigBottomSheet(
    title: String,
    exercise: Exercise,
    initialVariation: EquipmentVariation,
    initialSets: Int,
    initialReps: Int,
    initialWeightKg: Double,
    initialRestSeconds: Int,
    plans: List<WorkoutPlanWithItems>? = null,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirmExistingPlan: (
        planId: Long?,
        variation: EquipmentVariation,
        sets: Int,
        reps: Int,
        weightKg: Double,
        restSeconds: Int
    ) -> Unit,
    onConfirmNewPlan: ((
        newPlanName: String,
        newPlanGoal: String,
        variation: EquipmentVariation,
        sets: Int,
        reps: Int,
        weightKg: Double,
        restSeconds: Int
    ) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedVariation by remember { mutableStateOf(initialVariation) }
    var sets by remember { mutableIntStateOf(initialSets) }
    var reps by remember { mutableIntStateOf(initialReps) }
    var weightKg by remember { mutableDoubleStateOf(initialWeightKg) }
    var restSeconds by remember { mutableIntStateOf(initialRestSeconds) }

    var selectedPlanId by remember { mutableStateOf(plans?.firstOrNull()?.id) }
    var creatingNewPlan by remember { mutableStateOf(plans != null && plans.isEmpty()) }
    var newPlanName by remember { mutableStateOf("") }
    var newPlanGoal by remember { mutableStateOf("") }

    val availableVariations = remember(exercise) {
        if (exercise.variations.isEmpty()) listOf(initialVariation)
        else exercise.variations.map { it.equipment }
    }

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite
                    )
                    Text(
                        text = "${exercise.name} • ${exercise.primaryMuscle.displayName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberCyan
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

            // Optional Target Plan Selector (used when adding from Catalog / Detail)
            if (plans != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.detail_choose_plan),
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        plans.forEach { plan ->
                            LiquidGlassChip(
                                label = plan.name,
                                selected = !creatingNewPlan && selectedPlanId == plan.id,
                                accentColor = VoltLime,
                                onClick = {
                                    creatingNewPlan = false
                                    selectedPlanId = plan.id
                                },
                                modifier = Modifier.testTag("select_plan_${plan.id}")
                            )
                        }
                        if (onConfirmNewPlan != null) {
                            LiquidGlassChip(
                                label = stringResource(R.string.detail_quick_new_plan),
                                selected = creatingNewPlan,
                                accentColor = CyberCyan,
                                leadingIcon = Icons.Rounded.Add,
                                onClick = { creatingNewPlan = true },
                                modifier = Modifier.testTag("quick_new_plan_chip")
                            )
                        }
                    }

                    if (creatingNewPlan && onConfirmNewPlan != null) {
                        OutlinedTextField(
                            value = newPlanName,
                            onValueChange = { newPlanName = it },
                            label = { Text(stringResource(R.string.plans_name_label)) },
                            placeholder = { Text(stringResource(R.string.plans_name_placeholder)) },
                            singleLine = true,
                            colors = gymBroTextFieldColors(),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_new_plan_name")
                        )
                        OutlinedTextField(
                            value = newPlanGoal,
                            onValueChange = { newPlanGoal = it },
                            label = { Text(stringResource(R.string.plans_goal_label)) },
                            placeholder = { Text(stringResource(R.string.plans_goal_placeholder)) },
                            singleLine = true,
                            colors = gymBroTextFieldColors(),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Variation Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.plan_detail_variation),
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableVariations.forEach { equip ->
                        LiquidGlassChip(
                            label = equip.shortLabel,
                            selected = selectedVariation == equip,
                            accentColor = CyberCyan,
                            leadingIcon = Icons.Rounded.FitnessCenter,
                            onClick = { selectedVariation = equip },
                            modifier = Modifier.testTag("config_var_${equip.name}")
                        )
                    }
                }
            }

            // Precision Steppers Grid: Sets, Reps, Weight (kg), Rest (sec)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricStepper(
                    label = stringResource(R.string.plan_detail_sets),
                    valueText = sets.toString(),
                    onDecrement = { sets = (sets - 1).coerceAtLeast(1) },
                    onIncrement = { sets = (sets + 1).coerceAtMost(20) },
                    accentColor = VoltLime,
                    testTagPrefix = "sets",
                    modifier = Modifier.weight(1f)
                )
                MetricStepper(
                    label = stringResource(R.string.plan_detail_reps),
                    valueText = reps.toString(),
                    onDecrement = { reps = (reps - 1).coerceAtLeast(1) },
                    onIncrement = { reps = (reps + 1).coerceAtMost(100) },
                    accentColor = CyberCyan,
                    testTagPrefix = "reps",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricStepper(
                    label = stringResource(R.string.plan_detail_weight),
                    valueText = formatWeight(weightKg),
                    onDecrement = { weightKg = (weightKg - 2.5).coerceAtLeast(0.0) },
                    onIncrement = { weightKg = (weightKg + 2.5).coerceAtMost(500.0) },
                    accentColor = VoltLime,
                    testTagPrefix = "weight",
                    modifier = Modifier.weight(1f)
                )
                MetricStepper(
                    label = stringResource(R.string.plan_detail_rest),
                    valueText = "${restSeconds}s",
                    onDecrement = { restSeconds = (restSeconds - 15).coerceAtLeast(15) },
                    onIncrement = { restSeconds = (restSeconds + 15).coerceAtMost(600) },
                    accentColor = CyberCyan,
                    testTagPrefix = "rest",
                    modifier = Modifier.weight(1f)
                )
            }

            val canSubmit = if (plans != null) {
                if (creatingNewPlan) newPlanName.trim().isNotEmpty() else selectedPlanId != null
            } else {
                true
            }

            Button(
                onClick = {
                    if (plans != null && creatingNewPlan && onConfirmNewPlan != null) {
                        onConfirmNewPlan(
                            newPlanName.trim(),
                            newPlanGoal.trim(),
                            selectedVariation,
                            sets,
                            reps,
                            weightKg,
                            restSeconds
                        )
                    } else {
                        onConfirmExistingPlan(
                            selectedPlanId,
                            selectedVariation,
                            sets,
                            reps,
                            weightKg,
                            restSeconds
                        )
                    }
                },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = VoltLimeDark
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("confirm_exercise_config")
            ) {
                Icon(imageVector = Icons.Rounded.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = confirmLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun RestTimerGlassBanner(
    state: RestTimerState,
    onTogglePlay: () -> Unit,
    onAdd15Sec: () -> Unit,
    onReset: () -> Unit,
    onToggleAlerts: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ringColor = if (state.isFinished) SafeEmerald else CyberCyan
    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        accentColor = ringColor,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Glowing countdown ring
            Box(
                modifier = Modifier.size(64.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(64.dp)) {
                    drawArc(
                        color = PureWhite.copy(alpha = 0.12f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * state.progress,
                        useCenter = false,
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = formatSeconds(state.remainingSeconds),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = ringColor
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = ringColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.timer_title),
                        style = MaterialTheme.typography.labelMedium,
                        color = ringColor
                    )
                }
                Text(
                    text = if (state.isFinished) stringResource(R.string.timer_done) else state.exerciseName,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onAdd15Sec,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                            .testTag("timer_add_15")
                    ) {
                        Text(
                            text = stringResource(R.string.timer_add_15),
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite
                        )
                    }
                    OutlinedButton(
                        onClick = onReset,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                            .testTag("timer_reset")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = stringResource(R.string.timer_reset),
                            tint = PureWhite,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = onToggleAlerts,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                            .testTag("timer_alert_toggle")
                    ) {
                        Icon(
                            imageVector = if (state.alertEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                            contentDescription = stringResource(R.string.cd_timer_alert_toggle),
                            tint = if (state.alertEnabled) VoltLime else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .defaultMinSize(48.dp, 48.dp)
                        .clip(CircleShape)
                        .background(ringColor)
                        .testTag("timer_play_pause")
                        .clickable(onClick = onTogglePlay),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.cd_play_pause),
                        tint = OledBlack
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("timer_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.timer_close),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun gymBroTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = VoltLime,
    unfocusedBorderColor = GlassBorderBright.copy(alpha = 0.28f),
    focusedLabelColor = VoltLime,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = VoltLime,
    focusedTextColor = PureWhite,
    unfocusedTextColor = PureWhite,
    focusedContainerColor = GlassSurfaceElevated.copy(alpha = 0.6f),
    unfocusedContainerColor = GlassSurfaceElevated.copy(alpha = 0.45f)
)

fun formatWeight(weightKg: Double): String {
    return if (weightKg == 0.0) {
        "BW"
    } else if (weightKg % 1.0 == 0.0) {
        "${weightKg.toInt()}"
    } else {
        String.format(Locale.US, "%.1f", weightKg)
    }
}

fun formatSeconds(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
