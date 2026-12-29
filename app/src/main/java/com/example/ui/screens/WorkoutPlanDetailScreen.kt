package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.EquipmentVariation
import com.example.data.model.Exercise
import com.example.data.model.OverloadRiskLevel
import com.example.data.model.OverloadZone
import com.example.data.model.UserProfile
import com.example.data.model.Weekday
import com.example.data.model.WorkoutPlanItem
import com.example.data.model.WorkoutPlanWithItems
import com.example.ui.ActiveSetEntry
import com.example.ui.ActiveWorkoutState
import com.example.ui.GymBroAnalytics
import com.example.ui.OverloadSuggestion
import com.example.ui.RestTimerState
import com.example.ui.components.BarbellPlateAnd1RmSheet
import com.example.ui.components.DeletePlanConfirmDialog
import com.example.ui.components.ExerciseConfigBottomSheet
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.NeonPillBadge
import com.example.ui.components.PlanEditorDialog
import com.example.ui.components.RestTimerGlassBanner
import com.example.ui.components.SafeAlternativeSwapSheet
import com.example.ui.components.formatWeight
import com.example.ui.components.gymBroTextFieldColors
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.HotCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OledBlack
import com.example.ui.theme.PureOledBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoltLime
import com.example.ui.theme.VoltLimeDark
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutPlanDetailScreen(
    plan: WorkoutPlanWithItems?,
    allExercises: List<Exercise>,
    userProfile: UserProfile,
    restTimerState: RestTimerState,
    activeWorkout: ActiveWorkoutState?,
    overloadSuggestions: Map<String, OverloadSuggestion> = emptyMap(),
    onBack: () -> Unit,
    onUpdatePlan: (planId: Long, name: String, goal: String, scheduledDays: Set<Weekday>) -> Unit,
    onDuplicatePlan: (WorkoutPlanWithItems) -> Unit,
    onDeletePlan: (Long) -> Unit,
    onOpenExerciseDetail: (String) -> Unit,
    onAddExerciseToPlan: (
        planId: Long,
        exercise: Exercise,
        variation: EquipmentVariation,
        sets: Int,
        reps: Int,
        weightKg: Double,
        restSeconds: Int
    ) -> Unit,
    onUpdatePlanExercise: (
        item: WorkoutPlanItem,
        variation: EquipmentVariation,
        sets: Int,
        reps: Int,
        weightKg: Double,
        restSeconds: Int
    ) -> Unit,
    onSwapPlanExercise: (WorkoutPlanItem, Exercise) -> Unit,
    onRemovePlanExercise: (planId: Long, itemId: Long) -> Unit,
    onMovePlanExercise: (items: List<WorkoutPlanItem>, fromIndex: Int, toIndex: Int) -> Unit,
    onStartWorkout: (WorkoutPlanWithItems) -> Unit,
    onToggleActiveSet: (planItemId: Long, setNumber: Int) -> Unit,
    onUpdateActiveSet: (planItemId: Long, setNumber: Int, reps: Int, weightKg: Double) -> Unit,
    onToggleWarmup: (planItemId: Long, setNumber: Int) -> Unit = { _, _ -> },
    onSetRpe: (planItemId: Long, setNumber: Int, rpe: Int?) -> Unit = { _, _, _ -> },
    onAddActiveSet: (planItemId: Long) -> Unit = {},
    onRemoveActiveSet: (planItemId: Long, setNumber: Int) -> Unit = { _, _ -> },
    onApplyOverload: (planItemId: Long, weightKg: Double, reps: Int) -> Unit = { _, _, _ -> },
    onFinishWorkout: () -> Unit,
    onCancelWorkout: () -> Unit,
    onStartRestTimer: (exerciseName: String, seconds: Int) -> Unit,
    onToggleRestTimer: () -> Unit,
    onAddRest15: () -> Unit,
    onResetRestTimer: () -> Unit,
    onToggleRestAlerts: () -> Unit,
    onDismissRestTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditPlanDialog by remember { mutableStateOf(false) }
    var showDeletePlanDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<WorkoutPlanItem?>(null) }
    var swappingItem by remember { mutableStateOf<WorkoutPlanItem?>(null) }
    var showExercisePicker by remember { mutableStateOf(false) }
    var pendingAddExercise by remember { mutableStateOf<Exercise?>(null) }
    var plateCalcTarget by remember { mutableStateOf<Pair<Double, Int>?>(null) }

    if (plan == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Schema wordt geladen…", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    val isThisPlanActive = activeWorkout?.planId == plan.id

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            // Top App Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .defaultMinSize(48.dp, 48.dp)
                        .testTag("plan_detail_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = PureWhite
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plan.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite,
                        maxLines = 1
                    )
                    if (plan.goal.isNotEmpty()) {
                        Text(
                            text = plan.goal,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberCyan,
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = { onDuplicatePlan(plan) },
                    modifier = Modifier
                        .defaultMinSize(48.dp, 48.dp)
                        .testTag("plan_detail_duplicate_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_duplicate_plan),
                        tint = CyberCyan
                    )
                }
                IconButton(
                    onClick = { showEditPlanDialog = true },
                    modifier = Modifier
                        .defaultMinSize(48.dp, 48.dp)
                        .testTag("plan_detail_edit_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.cd_edit_plan),
                        tint = VoltLime
                    )
                }
                IconButton(
                    onClick = { showDeletePlanDialog = true },
                    modifier = Modifier
                        .defaultMinSize(48.dp, 48.dp)
                        .testTag("plan_detail_delete_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_plan),
                        tint = HotCrimson
                    )
                }
            }

            // Live Rest Timer Banner (when active)
            AnimatedVisibility(visible = restTimerState.isVisible) {
                RestTimerGlassBanner(
                    state = restTimerState,
                    onTogglePlay = onToggleRestTimer,
                    onAdd15Sec = onAddRest15,
                    onReset = onResetRestTimer,
                    onToggleAlerts = onToggleRestAlerts,
                    onDismiss = onDismissRestTimer,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Active Workout Live Session Banner
                val activeSession = activeWorkout?.takeIf { it.planId == plan.id }
                if (activeSession != null) {
                    item(key = "active_workout_banner") {
                        ActiveWorkoutSessionCard(
                            session = activeSession,
                            onFinish = onFinishWorkout,
                            onCancel = onCancelWorkout
                        )
                    }
                }

                // Summary glass strip
                item(key = "summary_strip") {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = VoltLime,
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            PlanStatCell(plan.items.size.toString(), "Oefeningen", VoltLime)
                            PlanStatCell(plan.totalSets.toString(), "Totaal sets", CyberCyan)
                            PlanStatCell(
                                value = "~${plan.estimatedMinutes}m",
                                label = if (plan.estimatedRestMinutes > 0) {
                                    stringResource(R.string.plan_detail_rest_included, plan.estimatedRestMinutes)
                                } else {
                                    "Geschatte duur"
                                },
                                color = PureWhite
                            )
                        }
                    }
                }

                // Personal profile injury conflict summary inside this plan
                val injuryConflicts = plan.items.filter { userProfile.conflictsWithInjury(it.exercise) }
                if (injuryConflicts.isNotEmpty()) {
                    item(key = "profile_injury_alert") {
                        val zonesText = injuryConflicts
                            .map { it.exercise.overloadZone.displayName }
                            .distinct()
                            .joinToString(", ")
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentColor = HotCrimson,
                            cornerRadius = 18.dp,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = HotCrimson,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = stringResource(R.string.profile_plan_injury_summary),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = HotCrimson
                                    )
                                    Text(
                                        text = "${injuryConflicts.size} oefening${if (injuryConflicts.size == 1) "" else "en"} in dit schema raken jouw opgegeven blessurezone ($zonesText). Tik op 'Veilig alternatief' om direct te wisselen.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PureWhite.copy(alpha = 0.92f)
                                    )
                                    if (userProfile.injuryNotes.isNotBlank()) {
                                        Text(
                                            text = "Notitie: \"${userProfile.injuryNotes}\"",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = VoltLime
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Lower-back cumulative overload warning card
                if (plan.highLowerBackLoadCount >= 2) {
                    item(key = "lower_back_alert") {
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentColor = HotCrimson,
                            cornerRadius = 18.dp,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = HotCrimson,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.plan_detail_overload_summary),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = HotCrimson
                                    )
                                    Text(
                                        text = "Dit schema bevat ${plan.highLowerBackLoadCount} oefeningen met een hoge onderrugbelasting. Wissel eventueel een oefening naar een veiliger alternatief.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PureWhite.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    }
                }

                if (plan.items.isEmpty()) {
                    item(key = "empty_plan_items") {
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
                                Icon(
                                    imageVector = Icons.Rounded.FitnessCenter,
                                    contentDescription = null,
                                    tint = CyberCyan,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = stringResource(R.string.plan_detail_empty_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite
                                )
                                Text(
                                    text = stringResource(R.string.plan_detail_empty_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(plan.items, key = { _, item -> item.id }) { index, item ->
                        val itemActiveSets = activeSession?.sets?.filter { it.planItemId == item.id }.orEmpty()
                        val suggestion = overloadSuggestions[item.exercise.id]
                        PlanExerciseItemCard(
                            item = item,
                            index = index,
                            totalCount = plan.items.size,
                            isPersonalInjury = userProfile.conflictsWithInjury(item.exercise),
                            isFocusMuscle = userProfile.matchesFocusMuscle(item.exercise),
                            activeSets = itemActiveSets,
                            overloadSuggestion = suggestion,
                            onToggleActiveSet = { setNum -> onToggleActiveSet(item.id, setNum) },
                            onUpdateActiveSet = { setNum, reps, kg ->
                                onUpdateActiveSet(item.id, setNum, reps, kg)
                            },
                            onToggleWarmup = { setNum -> onToggleWarmup(item.id, setNum) },
                            onSetRpe = { setNum, rpe -> onSetRpe(item.id, setNum, rpe) },
                            onAddActiveSet = { onAddActiveSet(item.id) },
                            onRemoveActiveSet = { setNum -> onRemoveActiveSet(item.id, setNum) },
                            onApplyOverload = { kg, reps -> onApplyOverload(item.id, kg, reps) },
                            onOpenPlateCalc = {
                                val topWeight = itemActiveSets.lastOrNull { !it.isWarmup }?.weightKg
                                    ?: item.weightKg
                                val topReps = itemActiveSets.lastOrNull { !it.isWarmup }?.reps
                                    ?: item.reps
                                plateCalcTarget = topWeight to topReps
                            },
                            onOpen3D = { onOpenExerciseDetail(item.exercise.id) },
                            onEdit = { editingItem = item },
                            onSwapSafeAlternative = { swappingItem = item },
                            onStartRest = { onStartRestTimer(item.exercise.name, item.restSeconds) },
                            onMoveUp = { onMovePlanExercise(plan.items, index, index - 1) },
                            onMoveDown = { onMovePlanExercise(plan.items, index, index + 1) },
                            onRemove = { onRemovePlanExercise(plan.id, item.id) }
                        )
                    }
                }
            }
        }

        // Bottom Action Dock: Start Workout + Add Exercise
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            if (!isThisPlanActive && plan.items.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onStartWorkout(plan) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VoltLime,
                            contentColor = VoltLimeDark
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(54.dp)
                            .testTag("start_workout_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.workout_start),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { showExercisePicker = true },
                        border = BorderStroke(1.2.dp, CyberCyan.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = OledBlack.copy(alpha = 0.85f),
                            contentColor = CyberCyan
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("add_exercise_to_plan_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Oefening",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Button(
                    onClick = { showExercisePicker = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoltLime,
                        contentColor = VoltLimeDark
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("add_exercise_to_plan_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.plan_detail_add_exercise),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showEditPlanDialog) {
        PlanEditorDialog(
            title = stringResource(R.string.plans_edit_dialog_title),
            initialName = plan.name,
            initialGoal = plan.goal,
            initialScheduledDays = plan.scheduledDays,
            onDismiss = { showEditPlanDialog = false },
            onSave = { name, goal, days ->
                onUpdatePlan(plan.id, name, goal, days)
                showEditPlanDialog = false
            }
        )
    }

    if (showDeletePlanDialog) {
        DeletePlanConfirmDialog(
            planName = plan.name,
            onDismiss = { showDeletePlanDialog = false },
            onConfirm = {
                showDeletePlanDialog = false
                onDeletePlan(plan.id)
                onBack()
            }
        )
    }

    editingItem?.let { item ->
        ExerciseConfigBottomSheet(
            title = stringResource(R.string.plan_detail_edit_exercise),
            exercise = item.exercise,
            initialVariation = item.selectedVariation,
            initialSets = item.sets,
            initialReps = item.reps,
            initialWeightKg = item.weightKg,
            initialRestSeconds = item.restSeconds,
            plans = null,
            confirmLabel = stringResource(R.string.plans_save),
            onDismiss = { editingItem = null },
            onConfirmExistingPlan = { _, variation, sets, reps, weightKg, restSec ->
                onUpdatePlanExercise(item, variation, sets, reps, weightKg, restSec)
                editingItem = null
            }
        )
    }

    swappingItem?.let { item ->
        val safeAlts = remember(item.exercise, allExercises, userProfile) {
            GymBroAnalytics.findSafeAlternatives(item.exercise, allExercises, userProfile)
        }
        SafeAlternativeSwapSheet(
            sourceExercise = item.exercise,
            alternatives = safeAlts,
            onDismiss = { swappingItem = null },
            onSelectAlternative = { replacement ->
                onSwapPlanExercise(item, replacement)
                swappingItem = null
            }
        )
    }

    plateCalcTarget?.let { (weightKg, reps) ->
        BarbellPlateAnd1RmSheet(
            initialWeightKg = weightKg,
            initialReps = reps,
            onDismiss = { plateCalcTarget = null }
        )
    }

    // Searchable local exercise picker sheet for adding directly into this plan
    if (showExercisePicker) {
        val pickerSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var pickerQuery by remember { mutableStateOf("") }
        val filtered = remember(allExercises, pickerQuery) {
            val q = pickerQuery.trim().lowercase()
            if (q.isEmpty()) allExercises
            else allExercises.filter {
                it.name.lowercase().contains(q) ||
                    it.primaryMuscle.displayName.lowercase().contains(q) ||
                    it.variations.any { v -> v.equipment.shortLabel.lowercase().contains(q) }
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showExercisePicker = false },
            sheetState = pickerSheetState,
            containerColor = GlassSurfaceDark,
            contentColor = PureWhite,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.plan_detail_add_exercise),
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite
                    )
                    IconButton(onClick = { showExercisePicker = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.timer_close), tint = PureWhite)
                    }
                }

                OutlinedTextField(
                    value = pickerQuery,
                    onValueChange = { pickerQuery = it },
                    placeholder = { Text(stringResource(R.string.exercises_search_placeholder)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VoltLime) },
                    singleLine = true,
                    colors = gymBroTextFieldColors(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("picker_search_input")
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { exercise ->
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pick_exercise_${exercise.id}"),
                            cornerRadius = 18.dp,
                            contentPadding = PaddingValues(14.dp),
                            onClick = {
                                showExercisePicker = false
                                pendingAddExercise = exercise
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = exercise.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        NeonPillBadge(
                                            text = exercise.primaryMuscle.displayName,
                                            accentColor = exercise.primaryMuscle.accentColor
                                        )
                                        if (exercise.overloadLevel != OverloadRiskLevel.LOW &&
                                            exercise.overloadZone != OverloadZone.NONE
                                        ) {
                                            NeonPillBadge(
                                                text = exercise.overloadZone.displayName,
                                                accentColor = exercise.overloadLevel.color,
                                                icon = Icons.Rounded.WarningAmber
                                            )
                                        }
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.plan_detail_add_exercise),
                                    tint = VoltLime
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingAddExercise?.let { exercise ->
        ExerciseConfigBottomSheet(
            title = stringResource(R.string.plan_detail_add_exercise),
            exercise = exercise,
            initialVariation = exercise.variations.firstOrNull()?.equipment ?: EquipmentVariation.DUMBBELL,
            initialSets = exercise.defaultSets,
            initialReps = exercise.defaultReps,
            initialWeightKg = exercise.defaultWeightKg,
            initialRestSeconds = exercise.defaultRestSeconds,
            plans = null,
            confirmLabel = stringResource(R.string.detail_add_to_plan),
            onDismiss = { pendingAddExercise = null },
            onConfirmExistingPlan = { _, variation, sets, reps, weightKg, restSec ->
                onAddExerciseToPlan(plan.id, exercise, variation, sets, reps, weightKg, restSec)
                pendingAddExercise = null
            }
        )
    }
}

@Composable
private fun ActiveWorkoutSessionCard(
    session: ActiveWorkoutState,
    onFinish: () -> Unit,
    onCancel: () -> Unit
) {
    val mins = session.elapsedSeconds / 60
    val secs = session.elapsedSeconds % 60
    val timeText = String.format(Locale.US, "%02d:%02d", mins, secs)

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_workout_banner"),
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
                NeonPillBadge(
                    text = stringResource(R.string.workout_active_badge),
                    accentColor = VoltLime,
                    icon = Icons.Rounded.PlayArrow,
                    filled = true
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = timeText,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = VoltLime
                    )
                    Text(
                        text = stringResource(R.string.workout_clock_includes_rest),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LinearProgressIndicator(
                progress = { session.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = SafeEmerald,
                trackColor = GlassBorderBright.copy(alpha = 0.16f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${session.completedCount}/${session.totalCount} sets afgerond",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    color = PureWhite
                )
                Text(
                    text = "${session.totalCompletedVolumeKg.toInt()} kg volume",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    color = CyberCyan
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    border = BorderStroke(1.dp, HotCrimson.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(0.9f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("cancel_workout_button")
                ) {
                    Text(
                        text = stringResource(R.string.workout_cancel),
                        color = HotCrimson,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = onFinish,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SafeEmerald,
                        contentColor = PureOledBlack
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1.4f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("finish_workout_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.workout_finish),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanStatCell(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PlanExerciseItemCard(
    item: WorkoutPlanItem,
    index: Int,
    totalCount: Int,
    isPersonalInjury: Boolean,
    isFocusMuscle: Boolean,
    activeSets: List<ActiveSetEntry>,
    overloadSuggestion: OverloadSuggestion?,
    onToggleActiveSet: (setNumber: Int) -> Unit,
    onUpdateActiveSet: (setNumber: Int, reps: Int, weightKg: Double) -> Unit,
    onToggleWarmup: (setNumber: Int) -> Unit,
    onSetRpe: (setNumber: Int, rpe: Int?) -> Unit,
    onAddActiveSet: () -> Unit,
    onRemoveActiveSet: (setNumber: Int) -> Unit,
    onApplyOverload: (weightKg: Double, reps: Int) -> Unit,
    onOpenPlateCalc: () -> Unit,
    onOpen3D: () -> Unit,
    onEdit: () -> Unit,
    onSwapSafeAlternative: () -> Unit,
    onStartRest: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit
) {
    val hasWarning = item.exercise.overloadZone != OverloadZone.NONE &&
        item.exercise.overloadLevel != OverloadRiskLevel.LOW
    val showSafeSwap = isPersonalInjury || item.exercise.overloadLevel == OverloadRiskLevel.HIGH
    val accent = when {
        isPersonalInjury -> HotCrimson
        isFocusMuscle -> VoltLime
        item.exercise.overloadLevel == OverloadRiskLevel.HIGH -> HotCrimson
        else -> CyberCyan
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("plan_item_${item.id}"),
        accentColor = accent,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header row: index + title + reorder/remove controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(VoltLime.copy(alpha = 0.16f))
                        .border(1.dp, VoltLime.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = VoltLime,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpen3D)
                ) {
                    Text(
                        text = item.exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        maxLines = 1
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.exercise.primaryMuscle.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                        Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = item.selectedVariation.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = VoltLime
                        )
                    }
                }

                if (index > 0) {
                    IconButton(
                        onClick = onMoveUp,
                        modifier = Modifier.testTag("move_up_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = stringResource(R.string.cd_move_up),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (index < totalCount - 1) {
                    IconButton(
                        onClick = onMoveDown,
                        modifier = Modifier.testTag("move_down_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDownward,
                            contentDescription = stringResource(R.string.cd_move_down),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("remove_item_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_remove_exercise),
                        tint = HotCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (isPersonalInjury || isFocusMuscle || hasWarning) {
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (isPersonalInjury) {
                        NeonPillBadge(
                            text = "${stringResource(R.string.profile_injury_alert_prefix)}: ${item.exercise.overloadZone.displayName}",
                            accentColor = HotCrimson,
                            icon = Icons.Rounded.WarningAmber,
                            filled = true
                        )
                    } else if (hasWarning) {
                        NeonPillBadge(
                            text = "Let op ${item.exercise.overloadZone.displayName}: ${item.exercise.overloadLevel.displayName}",
                            accentColor = item.exercise.overloadLevel.color,
                            icon = Icons.Rounded.WarningAmber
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
                }
            }

            // Previous performance + Progressive Overload Suggestion strip
            if (overloadSuggestion != null) {
                val prevWeightStr = if (overloadSuggestion.previousWeightKg <= 0.0) {
                    "BW"
                } else {
                    "${formatWeight(overloadSuggestion.previousWeightKg)} kg"
                }
                val rpePart = overloadSuggestion.previousRpe?.let { " • RPE $it" }.orEmpty()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(VoltLime.copy(alpha = 0.08f))
                        .border(1.dp, VoltLime.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = "Vorige: $prevWeightStr × ${overloadSuggestion.previousReps}$rpePart",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = PureWhite.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "Tip: ${overloadSuggestion.recommendationLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = VoltLime
                        )
                    }

                    if (activeSets.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .background(VoltLime)
                                .clickable {
                                    onApplyOverload(
                                        overloadSuggestion.suggestedWeightKg,
                                        overloadSuggestion.suggestedReps
                                    )
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("apply_overload_${item.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Toepassen",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = VoltLimeDark
                            )
                        }
                    }
                }
            }

            // Smart Safe-Alternative Swap button for injury conflicts or high overload exercises
            if (showSafeSwap) {
                OutlinedButton(
                    onClick = onSwapSafeAlternative,
                    border = BorderStroke(1.dp, SafeEmerald.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SafeEmerald.copy(alpha = 0.12f),
                        contentColor = SafeEmerald
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("swap_safe_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.safe_swap_button),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Live Set-by-Set Logger when Active Workout is running
            if (activeSets.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    activeSets.forEach { setEntry ->
                        ActiveSetRow(
                            entry = setEntry,
                            canRemove = activeSets.size > 1,
                            onToggleComplete = { onToggleActiveSet(setEntry.setNumber) },
                            onUpdateMetrics = { reps, kg ->
                                onUpdateActiveSet(setEntry.setNumber, reps, kg)
                            },
                            onToggleWarmup = { onToggleWarmup(setEntry.setNumber) },
                            onSelectRpe = { rpe -> onSetRpe(setEntry.setNumber, rpe) },
                            onRemove = { onRemoveActiveSet(setEntry.setNumber) }
                        )
                    }

                    OutlinedButton(
                        onClick = onAddActiveSet,
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CyberCyan.copy(alpha = 0.08f),
                            contentColor = CyberCyan
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("add_active_set_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.workout_add_set),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                // Monospace Metrics Grid: Sets | Reps | Weight | Rest
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(OledBlack.copy(alpha = 0.45f))
                        .border(1.dp, GlassBorderBright.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MetricMiniColumn("SETS", "${item.sets}", VoltLime)
                    MetricMiniColumn("REPS", "${item.reps}", CyberCyan)
                    MetricMiniColumn(
                        "GEWICHT",
                        if (item.weightKg == 0.0) "BW" else "${formatWeight(item.weightKg)} kg",
                        PureWhite
                    )
                    MetricMiniColumn("RUST", "${item.restSeconds}s", SolarAmber)
                }
            }

            // Action row: 3D view, Edit settings, Plate/1RM calc, Start Rest Timer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onOpen3D,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(0.85f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("item_3d_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ViewInAr,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("3D", color = CyberCyan, style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("item_edit_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Pas aan", color = PureWhite, style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = onOpenPlateCalc,
                    border = BorderStroke(1.dp, VoltLime.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(0.95f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("item_plate_calc_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Calculate,
                        contentDescription = stringResource(R.string.plate_calc_title),
                        tint = VoltLime,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("1RM", color = VoltLime, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onStartRest,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberCyan.copy(alpha = 0.22f),
                        contentColor = CyberCyan
                    ),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(0.95f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("item_rest_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Rust", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ActiveSetRow(
    entry: ActiveSetEntry,
    canRemove: Boolean,
    onToggleComplete: () -> Unit,
    onUpdateMetrics: (reps: Int, weightKg: Double) -> Unit,
    onToggleWarmup: () -> Unit,
    onSelectRpe: (Int?) -> Unit,
    onRemove: () -> Unit
) {
    val rowBg = when {
        entry.isWarmup && entry.isCompleted -> SolarAmber.copy(alpha = 0.16f)
        entry.isWarmup -> SolarAmber.copy(alpha = 0.08f)
        entry.isCompleted -> SafeEmerald.copy(alpha = 0.14f)
        else -> OledBlack.copy(alpha = 0.55f)
    }
    val rowBorder = when {
        entry.isWarmup -> SolarAmber.copy(alpha = 0.50f)
        entry.isCompleted -> SafeEmerald.copy(alpha = 0.55f)
        else -> GlassBorderBright.copy(alpha = 0.16f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(rowBg)
            .border(1.dp, rowBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Set number / Warm-up W toggle badge
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (entry.isWarmup) SolarAmber.copy(alpha = 0.25f)
                        else VoltLime.copy(alpha = 0.14f)
                    )
                    .border(
                        1.dp,
                        if (entry.isWarmup) SolarAmber else VoltLime.copy(alpha = 0.45f),
                        RoundedCornerShape(8.dp)
                    )
                    .clickable(onClick = onToggleWarmup)
                    .testTag("toggle_warmup_${entry.planItemId}_${entry.setNumber}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (entry.isWarmup) "W" else "${entry.setNumber}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (entry.isWarmup) SolarAmber else if (entry.isCompleted) SafeEmerald else VoltLime
                )
            }

            // Weight stepper (-2.5 / +2.5 kg)
            MiniStepperPill(
                text = if (entry.weightKg == 0.0) "BW" else "${formatWeight(entry.weightKg)}kg",
                textColor = PureWhite,
                onMinus = { onUpdateMetrics(entry.reps, (entry.weightKg - 2.5).coerceAtLeast(0.0)) },
                onPlus = { onUpdateMetrics(entry.reps, (entry.weightKg + 2.5).coerceAtMost(500.0)) },
                modifier = Modifier.weight(1.15f)
            )

            // Reps stepper (-1 / +1)
            MiniStepperPill(
                text = "${entry.reps}x",
                textColor = CyberCyan,
                onMinus = { onUpdateMetrics((entry.reps - 1).coerceAtLeast(1), entry.weightKg) },
                onPlus = { onUpdateMetrics((entry.reps + 1).coerceAtMost(100), entry.weightKg) },
                modifier = Modifier.weight(0.95f)
            )

            IconButton(
                onClick = onToggleComplete,
                modifier = Modifier.testTag("toggle_set_${entry.planItemId}_${entry.setNumber}")
            ) {
                Icon(
                    imageVector = if (entry.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = stringResource(R.string.workout_set_label, entry.setNumber),
                    tint = if (entry.isCompleted) SafeEmerald else PureWhite.copy(alpha = 0.55f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Compact secondary bar: Warmup tag hint + RPE selector (6-10) + Remove set button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (entry.isWarmup) stringResource(R.string.workout_warmup_tag) else "RPE",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (entry.isWarmup) SolarAmber else MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!entry.isWarmup) {
                    listOf(6, 7, 8, 9, 10).forEach { level ->
                        val selected = entry.rpe == level
                        val rpeColor = when (level) {
                            6, 7 -> SafeEmerald
                            8 -> CyberCyan
                            9 -> SolarAmber
                            else -> HotCrimson
                        }
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (selected) rpeColor else GlassSurfaceDark.copy(alpha = 0.7f)
                                )
                                .border(
                                    1.dp,
                                    if (selected) rpeColor else GlassBorderBright.copy(alpha = 0.16f),
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { onSelectRpe(if (selected) null else level) }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .testTag("rpe_${entry.planItemId}_${entry.setNumber}_$level"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$level",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) PureOledBlack else PureWhite.copy(alpha = 0.78f)
                            )
                        }
                    }
                }
            }

            if (canRemove) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onRemove)
                        .padding(4.dp)
                        .testTag("remove_active_set_${entry.planItemId}_${entry.setNumber}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Verwijder set",
                        tint = HotCrimson.copy(alpha = 0.8f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniStepperPill(
    text: String,
    textColor: Color,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(GlassSurfaceDark.copy(alpha = 0.85f))
            .border(1.dp, GlassBorderBright.copy(alpha = 0.14f), RoundedCornerShape(50))
            .padding(horizontal = 3.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(26.dp)
                .clip(CircleShape)
                .clickable(onClick = onMinus),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = "Minder",
                tint = PureWhite.copy(alpha = 0.8f),
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = text,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = textColor,
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(26.dp)
                .clip(CircleShape)
                .clickable(onClick = onPlus),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Meer",
                tint = VoltLime,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun MetricMiniColumn(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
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
