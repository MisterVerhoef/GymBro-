package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.EquipmentVariation
import com.example.data.model.Exercise
import com.example.data.model.ExerciseProgressStats
import com.example.data.model.OverloadRiskLevel
import com.example.data.model.OverloadZone
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutPlanWithItems
import com.example.ui.GymBroAnalytics
import com.example.ui.animation3d.Exercise3DViewer
import com.example.ui.components.ExerciseConfigBottomSheet
import com.example.ui.components.ExerciseProgressChartCard
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.NeonPillBadge
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.HotCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OledBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.VoltLime
import com.example.ui.theme.VoltLimeDark

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseDetailScreen(
    exercise: Exercise?,
    allExercises: List<Exercise>,
    progressStats: ExerciseProgressStats,
    plans: List<WorkoutPlanWithItems>,
    userProfile: UserProfile,
    onBack: () -> Unit,
    onOpenAlternative: (String) -> Unit,
    onDeleteCustomExercise: (exerciseId: String, name: String) -> Unit,
    onAddExerciseToPlan: (
        planId: Long,
        exercise: Exercise,
        variation: EquipmentVariation,
        sets: Int,
        reps: Int,
        weightKg: Double,
        restSeconds: Int
    ) -> Unit,
    onCreatePlanAndAddExercise: (
        planName: String,
        planGoal: String,
        exercise: Exercise,
        variation: EquipmentVariation,
        sets: Int,
        reps: Int,
        weightKg: Double,
        restSeconds: Int
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    if (exercise == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Oefening laden…", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    var selectedEquipment by remember(exercise.id) {
        mutableStateOf(exercise.variations.firstOrNull()?.equipment ?: EquipmentVariation.DUMBBELL)
    }
    var showAddToPlanSheet by remember { mutableStateOf(false) }

    val isPersonalInjury = userProfile.conflictsWithInjury(exercise)
    val isFocusMuscle = userProfile.matchesFocusMuscle(exercise)
    val safeAlternatives = remember(exercise.id, allExercises, userProfile) {
        GymBroAnalytics.findSafeAlternatives(exercise, allExercises, userProfile)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .defaultMinSize(48.dp, 48.dp)
                        .testTag("exercise_detail_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = PureWhite
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite,
                        maxLines = 1
                    )
                    Text(
                        text = "Primair: ${exercise.primaryMuscle.displayName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberCyan
                    )
                }

                if (exercise.isCustom) {
                    IconButton(
                        onClick = {
                            onDeleteCustomExercise(exercise.id, exercise.name)
                            onBack()
                        },
                        modifier = Modifier
                            .defaultMinSize(48.dp, 48.dp)
                            .testTag("delete_custom_exercise_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.custom_exercise_delete),
                            tint = HotCrimson
                        )
                    }
                }

                if (isFocusMuscle) {
                    NeonPillBadge(
                        text = stringResource(R.string.profile_focus_badge),
                        accentColor = VoltLime,
                        icon = Icons.Rounded.AutoAwesome,
                        filled = true
                    )
                } else {
                    NeonPillBadge(
                        text = exercise.primaryMuscle.displayName,
                        accentColor = CyberCyan,
                        filled = true
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Interactive 3D Biomechanical Animation Stage (live equipment + color-coded muscles/overload!)
                Exercise3DViewer(
                    exercise = exercise,
                    selectedEquipment = selectedEquipment,
                    personalInjuryMatch = isPersonalInjury
                )

                // Personal Injury Banner when exercise affects one of the user's profile injuries
                if (isPersonalInjury) {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("detail_personal_injury_banner"),
                        accentColor = HotCrimson,
                        cornerRadius = 22.dp
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = HotCrimson,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.profile_personal_warning_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = HotCrimson,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Je hebt ${exercise.overloadZone.displayName} als blessure opgegeven in je profiel. Wees extra voorzichtig, kies eventueel een vriendelijkere variatie of verlaag het gewicht.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite.copy(alpha = 0.94f)
                            )
                            if (userProfile.injuryNotes.isNotBlank()) {
                                Text(
                                    text = "Jouw notitie: \"${userProfile.injuryNotes}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VoltLime
                                )
                            }
                            if (safeAlternatives.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Veilige alternatieven voor ${exercise.primaryMuscle.displayName}:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SafeEmerald
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    safeAlternatives.take(3).forEach { alt ->
                                        LiquidGlassChip(
                                            label = alt.name,
                                            selected = false,
                                            accentColor = SafeEmerald,
                                            leadingIcon = Icons.Rounded.SwapHoriz,
                                            onClick = { onOpenAlternative(alt.id) },
                                            modifier = Modifier.testTag("detail_safe_alt_${alt.id}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Progress & PR Chart Card
                ExerciseProgressChartCard(stats = progressStats)

                // 2. Trained Muscle Groups Card
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = CyberCyan,
                    cornerRadius = 22.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.detail_muscles_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NeonPillBadge(
                                text = "Primair: ${exercise.primaryMuscle.displayName}",
                                accentColor = CyberCyan,
                                filled = true
                            )
                            exercise.secondaryMuscles.forEach { sec ->
                                NeonPillBadge(
                                    text = "Secundair: ${sec.displayName}",
                                    accentColor = ElectricIndigo
                                )
                            }
                        }
                    }
                }

                // 3. Overload & Injury Check Card
                val overloadColor = exercise.overloadLevel.color
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = overloadColor,
                    cornerRadius = 22.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (exercise.overloadLevel == OverloadRiskLevel.LOW) {
                                        Icons.Rounded.HealthAndSafety
                                    } else {
                                        Icons.Rounded.WarningAmber
                                    },
                                    contentDescription = null,
                                    tint = overloadColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.detail_overload_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                            }
                            NeonPillBadge(
                                text = if (exercise.overloadZone == OverloadZone.NONE) {
                                    exercise.overloadLevel.displayName
                                } else {
                                    exercise.overloadZone.displayName
                                },
                                accentColor = overloadColor,
                                filled = exercise.overloadLevel == OverloadRiskLevel.HIGH
                            )
                        }

                        Text(
                            text = exercise.overloadWarning,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.92f)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(OledBlack.copy(alpha = 0.45f))
                                .border(1.dp, overloadColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TipsAndUpdates,
                                contentDescription = null,
                                tint = VoltLime,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = exercise.safetyTip,
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                // 4. Equipment Variations Selector (Barbell, Dumbbell, Kettlebell, etc. — updates 3D model live!)
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = VoltLime,
                    cornerRadius = 22.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.FitnessCenter,
                                contentDescription = null,
                                tint = VoltLime,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.detail_variations_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                        }

                        exercise.variations.forEach { variationInfo ->
                            val isSelected = selectedEquipment == variationInfo.equipment
                            LiquidGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("variation_card_${variationInfo.equipment.name}"),
                                accentColor = if (isSelected) VoltLime else null,
                                cornerRadius = 16.dp,
                                contentPadding = PaddingValues(12.dp),
                                onClick = { selectedEquipment = variationInfo.equipment }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = variationInfo.equipment.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (isSelected) VoltLime else PureWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = variationInfo.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = VoltLime,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. Execution Steps Card
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.detail_steps_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        exercise.steps.forEachIndexed { idx, step ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(CyberCyan.copy(alpha = 0.18f))
                                        .border(1.dp, CyberCyan.copy(alpha = 0.55f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = CyberCyan
                                    )
                                }
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PureWhite.copy(alpha = 0.9f),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sticky Bottom CTA: Toevoegen aan schema
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(
                            OledBlack.copy(alpha = 0f),
                            OledBlack.copy(alpha = 0.88f),
                            OledBlack
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Button(
                onClick = { showAddToPlanSheet = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = VoltLimeDark
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("detail_add_to_plan_button")
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${stringResource(R.string.detail_add_to_plan)} (${selectedEquipment.shortLabel})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showAddToPlanSheet) {
        ExerciseConfigBottomSheet(
            title = stringResource(R.string.detail_add_to_plan),
            exercise = exercise,
            initialVariation = selectedEquipment,
            initialSets = exercise.defaultSets,
            initialReps = exercise.defaultReps,
            initialWeightKg = exercise.defaultWeightKg,
            initialRestSeconds = exercise.defaultRestSeconds,
            plans = plans,
            confirmLabel = stringResource(R.string.detail_add_to_plan),
            onDismiss = { showAddToPlanSheet = false },
            onConfirmExistingPlan = { planId, variation, sets, reps, weightKg, restSec ->
                if (planId != null) {
                    onAddExerciseToPlan(planId, exercise, variation, sets, reps, weightKg, restSec)
                }
                showAddToPlanSheet = false
            },
            onConfirmNewPlan = { planName, planGoal, variation, sets, reps, weightKg, restSec ->
                onCreatePlanAndAddExercise(
                    planName,
                    planGoal,
                    exercise,
                    variation,
                    sets,
                    reps,
                    weightKg,
                    restSec
                )
                showAddToPlanSheet = false
            }
        )
    }
}
