package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LinearScale
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsGymnastics
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.R
import com.example.data.model.EquipmentVariation
import com.example.data.model.Exercise
import com.example.data.model.MuscleGroup
import com.example.data.model.OverloadRiskLevel
import com.example.data.model.OverloadZone
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutPlanWithItems
import com.example.ui.components.CreateCustomExerciseSheet
import com.example.ui.components.ExerciseConfigBottomSheet
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.NeonPillBadge
import com.example.ui.components.gymBroTextFieldColors
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.HotCrimson
import com.example.ui.theme.OledBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoltLime
import com.example.ui.theme.VoltLimeDark

@Composable
fun ExerciseCatalogScreen(
    exercises: List<Exercise>,
    totalCatalogCount: Int,
    searchQuery: String,
    selectedMuscle: MuscleGroup?,
    selectedEquipment: EquipmentVariation?,
    lowerBackFriendlyOnly: Boolean,
    plans: List<WorkoutPlanWithItems>,
    userProfile: UserProfile,
    onSearchQueryChange: (String) -> Unit,
    onSelectMuscle: (MuscleGroup?) -> Unit,
    onSelectEquipment: (EquipmentVariation?) -> Unit,
    onToggleLowerBackFriendly: () -> Unit,
    onResetFilters: () -> Unit,
    onOpenExercise: (String) -> Unit,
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
    onCreateCustomExercise: (Exercise) -> Unit,
    modifier: Modifier = Modifier
) {
    var quickAddExercise by remember { mutableStateOf<Exercise?>(null) }
    var showCreateCustomSheet by remember { mutableStateOf(false) }
    val hasActiveFilter = searchQuery.isNotBlank() ||
        selectedMuscle != null ||
        selectedEquipment != null ||
        lowerBackFriendlyOnly

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            // Top Title + Local Database Badge + Custom Exercise button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.exercises_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = PureWhite
                    )
                    Text(
                        text = buildString {
                            append(stringResource(R.string.exercises_local_badge))
                            append(" • ")
                            if (hasActiveFilter) {
                                append("${exercises.size} / $totalCatalogCount")
                            } else {
                                append("$totalCatalogCount")
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                }

                Button(
                    onClick = { showCreateCustomSheet = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoltLime,
                        contentColor = VoltLimeDark
                    ),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("create_custom_exercise_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.custom_exercise_button),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Search input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text(stringResource(R.string.exercises_search_placeholder)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = VoltLime
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.testTag("clear_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_clear_search),
                                tint = PureWhite
                            )
                        }
                    }
                },
                singleLine = true,
                colors = gymBroTextFieldColors(),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("exercise_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Muscle Group + Lower-Back Safety Filter Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LiquidGlassChip(
                    label = stringResource(R.string.exercises_filter_all),
                    selected = selectedMuscle == null,
                    accentColor = VoltLime,
                    onClick = { onSelectMuscle(null) },
                    modifier = Modifier.testTag("filter_muscle_all")
                )
                LiquidGlassChip(
                    label = stringResource(R.string.exercises_filter_low_back_safe),
                    selected = lowerBackFriendlyOnly,
                    accentColor = SafeEmerald,
                    leadingIcon = Icons.Rounded.HealthAndSafety,
                    onClick = onToggleLowerBackFriendly,
                    modifier = Modifier.testTag("filter_lower_back_safe")
                )
                MuscleGroup.entries.forEach { muscle ->
                    LiquidGlassChip(
                        label = muscle.displayName,
                        selected = selectedMuscle == muscle,
                        accentColor = muscle.accentColor,
                        onClick = { onSelectMuscle(muscle) },
                        modifier = Modifier.testTag("filter_muscle_${muscle.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Quick Equipment Filter Strip (Kabel, Machine, Barbell, Dumbbell, Kettlebell, Bodyweight, Band)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LiquidGlassChip(
                    label = stringResource(R.string.exercises_filter_all_equipment),
                    selected = selectedEquipment == null,
                    accentColor = CyberCyan,
                    leadingIcon = Icons.Rounded.AllInclusive,
                    onClick = { onSelectEquipment(null) },
                    modifier = Modifier.testTag("filter_equipment_all")
                )
                EquipmentVariation.entries.forEach { equipment ->
                    LiquidGlassChip(
                        label = equipment.shortLabel,
                        selected = selectedEquipment == equipment,
                        accentColor = CyberCyan,
                        leadingIcon = equipmentFilterIcon(equipment),
                        onClick = { onSelectEquipment(equipment) },
                        modifier = Modifier.testTag("filter_equipment_${equipment.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (exercises.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = CyberCyan,
                        contentPadding = PaddingValues(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.exercises_empty_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite
                            )
                            Text(
                                text = stringResource(R.string.exercises_empty_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (hasActiveFilter) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = onResetFilters,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VoltLime,
                                        contentColor = VoltLimeDark
                                    ),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("reset_catalog_filters_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.exercises_reset_filters),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(exercises, key = { it.id }) { exercise ->
                        ExerciseCatalogCard(
                            exercise = exercise,
                            isPersonalInjury = userProfile.conflictsWithInjury(exercise),
                            isFocusMuscle = userProfile.matchesFocusMuscle(exercise),
                            onClick = { onOpenExercise(exercise.id) },
                            onQuickAdd = { quickAddExercise = exercise }
                        )
                    }
                }
            }
        }
    }

    quickAddExercise?.let { exercise ->
        val preselectedVariation = selectedEquipment
            ?.takeIf { eq -> exercise.variations.any { it.equipment == eq } }
            ?: exercise.variations.firstOrNull()?.equipment
            ?: EquipmentVariation.DUMBBELL
        ExerciseConfigBottomSheet(
            title = stringResource(R.string.detail_add_to_plan),
            exercise = exercise,
            initialVariation = preselectedVariation,
            initialSets = exercise.defaultSets,
            initialReps = exercise.defaultReps,
            initialWeightKg = exercise.defaultWeightKg,
            initialRestSeconds = exercise.defaultRestSeconds,
            plans = plans,
            confirmLabel = stringResource(R.string.detail_add_to_plan),
            onDismiss = { quickAddExercise = null },
            onConfirmExistingPlan = { planId, variation, sets, reps, weightKg, restSec ->
                if (planId != null) {
                    onAddExerciseToPlan(planId, exercise, variation, sets, reps, weightKg, restSec)
                }
                quickAddExercise = null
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
                quickAddExercise = null
            }
        )
    }

    if (showCreateCustomSheet) {
        CreateCustomExerciseSheet(
            onDismiss = { showCreateCustomSheet = false },
            onCreateExercise = { created ->
                onCreateCustomExercise(created)
                showCreateCustomSheet = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseCatalogCard(
    exercise: Exercise,
    isPersonalInjury: Boolean,
    isFocusMuscle: Boolean,
    onClick: () -> Unit,
    onQuickAdd: () -> Unit
) {
    val cardAccent = when {
        isPersonalInjury -> HotCrimson
        isFocusMuscle -> VoltLime
        exercise.overloadLevel == OverloadRiskLevel.HIGH -> HotCrimson
        exercise.overloadLevel == OverloadRiskLevel.MODERATE -> SolarAmber
        else -> exercise.primaryMuscle.accentColor
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exercise_card_${exercise.id}"),
        accentColor = cardAccent,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (exercise.isCustom) {
                            NeonPillBadge(
                                text = stringResource(R.string.custom_exercise_badge),
                                accentColor = ElectricIndigo,
                                filled = true
                            )
                        }
                        if (isFocusMuscle) {
                            NeonPillBadge(
                                text = stringResource(R.string.profile_focus_badge),
                                accentColor = VoltLime,
                                icon = Icons.Rounded.AutoAwesome,
                                filled = true
                            )
                        }
                        if (isPersonalInjury) {
                            NeonPillBadge(
                                text = "${stringResource(R.string.profile_injury_alert_prefix)}: ${exercise.overloadZone.displayName}",
                                accentColor = HotCrimson,
                                icon = Icons.Rounded.WarningAmber,
                                filled = true
                            )
                        }
                        NeonPillBadge(
                            text = exercise.primaryMuscle.displayName,
                            accentColor = CyberCyan,
                            filled = !isFocusMuscle
                        )
                        exercise.secondaryMuscles.take(2).forEach { sec ->
                            NeonPillBadge(
                                text = sec.displayName,
                                accentColor = ElectricIndigo
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Quick add to workout plan button
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .defaultMinSize(48.dp, 48.dp)
                        .clip(CircleShape)
                        .background(VoltLime)
                        .testTag("quick_add_${exercise.id}")
                        .clickable(onClick = onQuickAdd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.detail_add_to_plan),
                        tint = OledBlack
                    )
                }
            }

            // Explicit Overload / Strain Indicator Bar
            val riskColor = exercise.overloadLevel.color
            val riskLabel = if (exercise.overloadZone == OverloadZone.NONE) {
                "Veilig voor onderrug & gewrichten"
            } else {
                "${exercise.overloadZone.displayName}: ${exercise.overloadLevel.displayName}"
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(riskColor.copy(alpha = 0.12f))
                    .border(1.dp, riskColor.copy(alpha = 0.38f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (exercise.overloadLevel == OverloadRiskLevel.LOW) {
                        Icons.Rounded.HealthAndSafety
                    } else {
                        Icons.Rounded.WarningAmber
                    },
                    contentDescription = null,
                    tint = riskColor,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = riskLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = riskColor
                    )
                    Text(
                        text = exercise.overloadWarning,
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.85f),
                        maxLines = 2
                    )
                }
            }

            // Bottom row: Equipment Variations + 3D Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = exercise.variations.joinToString(" • ") { it.equipment.shortLabel },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.ViewInAr,
                        contentDescription = null,
                        tint = VoltLime,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "3D Animatie",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = VoltLime
                    )
                }
            }
        }
    }
}

private fun equipmentFilterIcon(equipment: EquipmentVariation): ImageVector = when (equipment) {
    EquipmentVariation.BARBELL -> Icons.Rounded.FitnessCenter
    EquipmentVariation.DUMBBELL -> Icons.Rounded.FitnessCenter
    EquipmentVariation.KETTLEBELL -> Icons.Rounded.SportsGymnastics
    EquipmentVariation.CABLE -> Icons.Rounded.Cable
    EquipmentVariation.MACHINE -> Icons.Rounded.PrecisionManufacturing
    EquipmentVariation.BODYWEIGHT -> Icons.Rounded.AccessibilityNew
    EquipmentVariation.RESISTANCE_BAND -> Icons.Rounded.LinearScale
}
