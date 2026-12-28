package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AnimationMotionType
import com.example.data.model.EquipmentVariation
import com.example.data.model.Exercise
import com.example.data.model.ExerciseVariationInfo
import com.example.data.model.MuscleGroup
import com.example.data.model.OverloadRiskLevel
import com.example.data.model.OverloadZone
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.OledBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.VoltLime
import com.example.ui.theme.VoltLimeDark
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafeAlternativeSwapSheet(
    sourceExercise: Exercise,
    alternatives: List<Exercise>,
    onDismiss: () -> Unit,
    onSelectAlternative: (Exercise) -> Unit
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.safe_swap_sheet_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite
                    )
                    Text(
                        text = "${sourceExercise.name} → ${stringResource(R.string.safe_swap_sheet_subtitle)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SafeEmerald
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(48.dp, 48.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.timer_close), tint = PureWhite)
                }
            }

            if (alternatives.isEmpty()) {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = CyberCyan,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.safe_swap_none),
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite
                    )
                }
            } else {
                alternatives.forEach { alt ->
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("safe_alt_${alt.id}"),
                        accentColor = SafeEmerald,
                        cornerRadius = 18.dp,
                        contentPadding = PaddingValues(14.dp),
                        onClick = { onSelectAlternative(alt) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = alt.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    NeonPillBadge(
                                        text = alt.primaryMuscle.displayName,
                                        accentColor = CyberCyan
                                    )
                                    NeonPillBadge(
                                        text = alt.overloadLevel.displayName,
                                        accentColor = SafeEmerald,
                                        icon = Icons.Rounded.HealthAndSafety
                                    )
                                }
                                Text(
                                    text = alt.safetyTip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }

                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = stringResource(R.string.safe_swap_button),
                                tint = VoltLime,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private val motionPresetOptions: List<Pair<AnimationMotionType, String>> = listOf(
    AnimationMotionType.SQUAT to "Squat / Kniebuiging",
    AnimationMotionType.BENCH_PRESS to "Bankdrukken / Press",
    AnimationMotionType.DEADLIFT to "Hip Hinge / Deadlift",
    AnimationMotionType.BENT_OVER_ROW to "Row / Trekken",
    AnimationMotionType.PULL_UP to "Optrekken / Pulldown",
    AnimationMotionType.OVERHEAD_PRESS to "Schouderdrukken",
    AnimationMotionType.LATERAL_RAISE to "Zijwaarts heffen",
    AnimationMotionType.BICEP_CURL to "Arm Curl",
    AnimationMotionType.TRICEP_PUSHDOWN to "Tricep Pushdown",
    AnimationMotionType.LUNGE to "Lunge / Split Squat",
    AnimationMotionType.LEG_EXTENSION to "Leg Extension",
    AnimationMotionType.LEG_CURL to "Leg Curl",
    AnimationMotionType.CALF_RAISE to "Calf Raise",
    AnimationMotionType.OVERHEAD_TRICEP_EXT to "Overhead Triceps",
    AnimationMotionType.SHRUG to "Shrug (Traps)",
    AnimationMotionType.GLUTE_KICKBACK to "Glute Kickback",
    AnimationMotionType.HIP_THRUST to "Hip Thrust / Brug",
    AnimationMotionType.PLANK to "Plank / Core",
    AnimationMotionType.SIDE_PLANK to "Side Plank",
    AnimationMotionType.EXTERNAL_ROTATION to "Schouderrotatie",
    AnimationMotionType.FARMERS_CARRY to "Carry / Walk",
    AnimationMotionType.BIRD_DOG to "Bird-Dog / Stabiliteit"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateCustomExerciseSheet(
    onDismiss: () -> Unit,
    onCreateExercise: (Exercise) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf("") }
    var primaryMuscle by remember { mutableStateOf(MuscleGroup.CHEST) }
    var overloadZone by remember { mutableStateOf(OverloadZone.NONE) }
    var overloadLevel by remember { mutableStateOf(OverloadRiskLevel.LOW) }
    var warningText by remember { mutableStateOf("") }
    var tipText by remember { mutableStateOf("") }
    var selectedEquipments by remember { mutableStateOf(setOf(EquipmentVariation.DUMBBELL, EquipmentVariation.BARBELL)) }
    var selectedMotion by remember { mutableStateOf(AnimationMotionType.BENCH_PRESS) }
    var defaultSets by remember { mutableIntStateOf(3) }
    var defaultReps by remember { mutableIntStateOf(10) }
    var defaultWeightKg by remember { mutableDoubleStateOf(20.0) }
    var defaultRestSeconds by remember { mutableIntStateOf(90) }

    val canSave = name.trim().isNotEmpty() && selectedEquipments.isNotEmpty()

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
                Text(
                    text = stringResource(R.string.custom_exercise_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(48.dp, 48.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.timer_close), tint = PureWhite)
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.custom_exercise_name_label)) },
                placeholder = { Text(stringResource(R.string.custom_exercise_name_placeholder)) },
                singleLine = true,
                colors = gymBroTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_exercise_name_input")
            )

            Text(
                text = "Primaire spiergroep",
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MuscleGroup.entries.forEach { muscle ->
                    LiquidGlassChip(
                        label = muscle.displayName,
                        selected = primaryMuscle == muscle,
                        accentColor = CyberCyan,
                        onClick = { primaryMuscle = muscle }
                    )
                }
            }

            Text(
                text = "Overbelastingszone & Risico",
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OverloadZone.entries.forEach { zone ->
                    LiquidGlassChip(
                        label = zone.displayName,
                        selected = overloadZone == zone,
                        accentColor = overloadLevel.color,
                        onClick = {
                            overloadZone = zone
                            if (zone == OverloadZone.NONE) {
                                overloadLevel = OverloadRiskLevel.LOW
                            }
                        }
                    )
                }
            }

            if (overloadZone != OverloadZone.NONE) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OverloadRiskLevel.entries.forEach { level ->
                        LiquidGlassChip(
                            label = level.displayName,
                            selected = overloadLevel == level,
                            accentColor = level.color,
                            onClick = { overloadLevel = level }
                        )
                    }
                }
            }

            Text(
                text = "Materiaalvariaties",
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EquipmentVariation.entries.forEach { equip ->
                    val selected = equip in selectedEquipments
                    LiquidGlassChip(
                        label = equip.shortLabel,
                        selected = selected,
                        accentColor = VoltLime,
                        onClick = {
                            selectedEquipments = if (selected && selectedEquipments.size > 1) {
                                selectedEquipments - equip
                            } else {
                                selectedEquipments + equip
                            }
                        }
                    )
                }
            }

            Text(
                text = stringResource(R.string.custom_exercise_motion_label),
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                motionPresetOptions.forEach { (motion, label) ->
                    LiquidGlassChip(
                        label = label,
                        selected = selectedMotion == motion,
                        accentColor = CyberCyan,
                        onClick = { selectedMotion = motion }
                    )
                }
            }

            OutlinedTextField(
                value = warningText,
                onValueChange = { warningText = it },
                label = { Text(stringResource(R.string.custom_exercise_warning_label)) },
                placeholder = { Text("bijv. Let op rechte onderrug tijdens uitvoering") },
                colors = gymBroTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = tipText,
                onValueChange = { tipText = it },
                label = { Text(stringResource(R.string.custom_exercise_tip_label)) },
                placeholder = { Text("bijv. Voer gecontroleerd uit met strakke core") },
                colors = gymBroTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricStepper(
                    label = stringResource(R.string.plan_detail_sets),
                    valueText = "$defaultSets",
                    onDecrement = { defaultSets = (defaultSets - 1).coerceAtLeast(1) },
                    onIncrement = { defaultSets = (defaultSets + 1).coerceAtMost(20) },
                    accentColor = VoltLime,
                    modifier = Modifier.weight(1f)
                )
                MetricStepper(
                    label = stringResource(R.string.plan_detail_reps),
                    valueText = "$defaultReps",
                    onDecrement = { defaultReps = (defaultReps - 1).coerceAtLeast(1) },
                    onIncrement = { defaultReps = (defaultReps + 1).coerceAtMost(100) },
                    accentColor = CyberCyan,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricStepper(
                    label = stringResource(R.string.plan_detail_weight),
                    valueText = formatWeight(defaultWeightKg),
                    onDecrement = { defaultWeightKg = (defaultWeightKg - 2.5).coerceAtLeast(0.0) },
                    onIncrement = { defaultWeightKg = (defaultWeightKg + 2.5).coerceAtMost(500.0) },
                    accentColor = VoltLime,
                    modifier = Modifier.weight(1f)
                )
                MetricStepper(
                    label = stringResource(R.string.plan_detail_rest),
                    valueText = "${defaultRestSeconds}s",
                    onDecrement = { defaultRestSeconds = (defaultRestSeconds - 15).coerceAtLeast(15) },
                    onIncrement = { defaultRestSeconds = (defaultRestSeconds + 15).coerceAtMost(600) },
                    accentColor = CyberCyan,
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = {
                    val cleanName = name.trim()
                    val customExercise = Exercise(
                        id = "custom_${UUID.randomUUID().toString().take(8)}",
                        name = cleanName,
                        primaryMuscle = primaryMuscle,
                        secondaryMuscles = emptyList(),
                        overloadZone = overloadZone,
                        overloadLevel = overloadLevel,
                        overloadWarning = warningText.trim().ifEmpty {
                            if (overloadZone == OverloadZone.NONE) {
                                "Eigen oefening zonder verhoogd overbelastingsrisico."
                            } else {
                                "Let op belasting rond ${overloadZone.displayName} tijdens uitvoering."
                            }
                        },
                        safetyTip = tipText.trim().ifEmpty {
                            "Voer elke herhaling gecontroleerd uit met strakke core-spanning."
                        },
                        variations = selectedEquipments.map { equip ->
                            ExerciseVariationInfo(
                                equipment = equip,
                                note = "Eigen variatie met ${equip.displayName}."
                            )
                        },
                        steps = listOf(
                            "Neem een stabiele uitgangshouding aan en span je core aan.",
                            "Voer de beweging gecontroleerd uit met volledige focus op ${primaryMuscle.displayName}.",
                            "Keer rustig terug naar de startpositie zonder te forceren."
                        ),
                        motionType = selectedMotion,
                        defaultSets = defaultSets,
                        defaultReps = defaultReps,
                        defaultWeightKg = defaultWeightKg,
                        defaultRestSeconds = defaultRestSeconds,
                        isCustom = true
                    )
                    onCreateExercise(customExercise)
                },
                enabled = canSave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = VoltLimeDark
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_custom_exercise_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.plans_save),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
