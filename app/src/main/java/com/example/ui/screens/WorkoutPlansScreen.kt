package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.ui.draw.shadow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.MuscleGroup
import com.example.data.model.Weekday
import com.example.data.model.WorkoutPlanWithItems
import com.example.data.model.WorkoutSessionSummary
import com.example.ui.MuscleVolumeSummary
import com.example.ui.WeeklyWorkoutOverview
import com.example.ui.WorkoutConsistencySummary
import com.example.ui.components.DeletePlanConfirmDialog
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.NeonPillBadge
import com.example.ui.components.PlanEditorDialog
import com.example.ui.components.RecentWorkoutsCard
import com.example.ui.components.WeeklyMuscleVolumeCard
import com.example.ui.components.WeeklyWorkoutOverviewCard
import com.example.ui.components.WorkoutStreakHeatmapCard
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.HotCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OledBlack
import com.example.ui.theme.PureOledBlack
import com.example.ui.theme.PureStageWhite
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoltLime
import com.example.ui.theme.VoltLimeDark

@Composable
fun WorkoutPlansScreen(
    plans: List<WorkoutPlanWithItems>,
    totalExercisesInDb: Int,
    weeklyOverview: WeeklyWorkoutOverview,
    weeklyVolumes: List<MuscleVolumeSummary>,
    recentSessions: List<WorkoutSessionSummary>,
    workoutConsistency: WorkoutConsistencySummary = WorkoutConsistencySummary(
        currentDayStreak = 0,
        activeWeeksStreak = 0,
        workoutsLast7Days = 0,
        totalWorkouts = 0,
        heatmapDays = emptyList()
    ),
    onOpenPlan: (Long) -> Unit,
    onStartWorkoutFromWeek: (WorkoutPlanWithItems) -> Unit,
    onTogglePlanWeekday: (planId: Long, day: Weekday) -> Unit,
    onCreatePlan: (name: String, goal: String, scheduledDays: Set<Weekday>, onCreated: (Long) -> Unit) -> Unit,
    onUpdatePlan: (planId: Long, name: String, goal: String, scheduledDays: Set<Weekday>) -> Unit,
    onDuplicatePlan: (WorkoutPlanWithItems) -> Unit,
    onDeletePlan: (Long) -> Unit,
    onDeleteSession: (Long) -> Unit,
    onSelectVolumeMuscle: (MuscleGroup) -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenThemePicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingPlan by remember { mutableStateOf<WorkoutPlanWithItems?>(null) }
    var deletingPlan by remember { mutableStateOf<WorkoutPlanWithItems?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Compact Liquid Glass Hero Banner
            item(key = "hero_header") {
                GymBroHeroHeader(
                    planCount = plans.size,
                    exerciseCount = totalExercisesInDb,
                    onExploreCatalog = onOpenCatalog,
                    onOpenThemePicker = onOpenThemePicker
                )
            }

            // Interactive Monday-to-Sunday Weekly Workout Overview Strip
            item(key = "weekly_overview_strip") {
                WeeklyWorkoutOverviewCard(
                    overview = weeklyOverview,
                    allPlans = plans,
                    onOpenPlan = onOpenPlan,
                    onStartWorkout = onStartWorkoutFromWeek,
                    onTogglePlanWeekday = onTogglePlanWeekday
                )
            }

            item(key = "section_title") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.plans_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    NeonPillBadge(
                        text = "${plans.size} actief",
                        accentColor = VoltLime
                    )
                }
            }

            if (plans.isEmpty()) {
                item(key = "empty_plans") {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = CyberCyan,
                        contentPadding = PaddingValues(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(VoltLime.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FitnessCenter,
                                    contentDescription = null,
                                    tint = VoltLime,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = stringResource(R.string.plans_empty_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite
                            )
                            Text(
                                text = stringResource(R.string.plans_empty_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = { showCreateDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VoltLime,
                                    contentColor = VoltLimeDark
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("empty_create_plan_button")
                            ) {
                                Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.plans_new_button), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(plans, key = { it.id }) { plan ->
                    WorkoutPlanGlassCard(
                        plan = plan,
                        onClick = { onOpenPlan(plan.id) },
                        onDuplicate = { onDuplicatePlan(plan) },
                        onEdit = { editingPlan = plan },
                        onDelete = { deletingPlan = plan }
                    )
                }
            }

            if (workoutConsistency.heatmapDays.isNotEmpty()) {
                item(key = "workout_streak_heatmap") {
                    WorkoutStreakHeatmapCard(consistency = workoutConsistency)
                }
            }

            if (weeklyVolumes.isNotEmpty()) {
                item(key = "weekly_volume_balance") {
                    WeeklyMuscleVolumeCard(
                        volumes = weeklyVolumes,
                        onSelectMuscle = onSelectVolumeMuscle
                    )
                }
            }

            item(key = "recent_workouts") {
                RecentWorkoutsCard(
                    sessions = recentSessions,
                    onDeleteSession = onDeleteSession
                )
            }
        }

        // Sleek compact Electric Volt pill FAB (48dp accessible touch height, less screen bulk)
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 12.dp)
                .shadow(10.dp, RoundedCornerShape(50))
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(RoundedCornerShape(50))
                .background(VoltLime)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = VoltLimeDark),
                    onClick = { showCreateDialog = true }
                )
                .testTag("create_plan_fab")
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = VoltLimeDark,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.plans_new_button),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = VoltLimeDark
            )
        }
    }

    if (showCreateDialog) {
        PlanEditorDialog(
            title = stringResource(R.string.plans_create_dialog_title),
            onDismiss = { showCreateDialog = false },
            onSave = { name, goal, days ->
                showCreateDialog = false
                onCreatePlan(name, goal, days) { createdId ->
                    onOpenPlan(createdId)
                }
            }
        )
    }

    editingPlan?.let { target ->
        PlanEditorDialog(
            title = stringResource(R.string.plans_edit_dialog_title),
            initialName = target.name,
            initialGoal = target.goal,
            initialScheduledDays = target.scheduledDays,
            onDismiss = { editingPlan = null },
            onSave = { name, goal, days ->
                onUpdatePlan(target.id, name, goal, days)
                editingPlan = null
            }
        )
    }

    deletingPlan?.let { target ->
        DeletePlanConfirmDialog(
            planName = target.name,
            onDismiss = { deletingPlan = null },
            onConfirm = {
                onDeletePlan(target.id)
                deletingPlan = null
            }
        )
    }
}

@Composable
private fun GymBroHeroHeader(
    planCount: Int,
    exerciseCount: Int,
    onExploreCatalog: () -> Unit,
    onOpenThemePicker: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        VoltLime.copy(alpha = 0.55f),
                        GlassBorderBright.copy(alpha = 0.25f),
                        CyberCyan.copy(alpha = 0.45f)
                    )
                ),
                RoundedCornerShape(20.dp)
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_gymbro_hero_1796451422072),
            contentDescription = stringResource(R.string.cd_hero_banner),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            PureOledBlack.copy(alpha = 0.48f),
                            PureOledBlack.copy(alpha = 0.78f),
                            PureOledBlack.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "GYM",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureStageWhite
                    )
                    Text(
                        text = "BRO",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = VoltLime
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeonPillBadge(
                        text = "$exerciseCount oefeningen",
                        accentColor = CyberCyan,
                        icon = Icons.Rounded.Storage,
                        modifier = Modifier.testTag("hero_catalog_badge")
                    )
                    IconButton(
                        onClick = onOpenThemePicker,
                        modifier = Modifier.testTag("hero_theme_picker_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(PureStageWhite.copy(alpha = 0.14f))
                                .border(1.dp, VoltLime.copy(alpha = 0.55f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = stringResource(R.string.cd_open_theme_picker),
                                tint = VoltLime,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    HeroMiniStat(value = planCount.toString(), label = "Schema's", color = VoltLime)
                    HeroMiniStat(value = "3D", label = "Spiermodel", color = CyberCyan)
                    HeroMiniStat(value = "100%", label = "Offline", color = PureStageWhite)
                }

                Button(
                    onClick = onExploreCatalog,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PureStageWhite.copy(alpha = 0.14f),
                        contentColor = PureStageWhite
                    ),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("hero_explore_exercises")
                ) {
                    Text(
                        text = "Catalogus",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMiniStat(value: String, label: String, color: Color) {
    Column {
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
            color = PureStageWhite.copy(alpha = 0.72f)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorkoutPlanGlassCard(
    plan: WorkoutPlanWithItems,
    onClick: () -> Unit,
    onDuplicate: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = if (plan.highLowerBackLoadCount >= 2) SolarAmber else CyberCyan

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("plan_card_${plan.id}"),
        accentColor = accent,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(12.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plan.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        maxLines = 1
                    )
                    if (plan.goal.isNotEmpty()) {
                        Text(
                            text = plan.goal,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onDuplicate,
                        modifier = Modifier.testTag("duplicate_plan_${plan.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.cd_duplicate_plan),
                            tint = VoltLime,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_plan_${plan.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.cd_edit_plan),
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_plan_${plan.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_plan),
                            tint = HotCrimson,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Compact combined metrics + muscle badges row
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                NeonPillBadge(
                    text = "${plan.items.size} oef",
                    accentColor = VoltLime
                )
                NeonPillBadge(
                    text = "${plan.totalSets} sets",
                    accentColor = CyberCyan
                )
                if (plan.scheduledDays.isNotEmpty()) {
                    val daysLabel = plan.scheduledDays
                        .sortedBy { it.ordinal }
                        .joinToString(" • ") { it.shortLabel }
                    NeonPillBadge(
                        text = daysLabel,
                        accentColor = VoltLime,
                        icon = Icons.Rounded.CalendarMonth
                    )
                }
                if (plan.estimatedMinutes > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "~${plan.estimatedMinutes}m",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                plan.targetedMuscles.forEach { muscle ->
                    NeonPillBadge(
                        text = muscle.displayName,
                        accentColor = muscle.accentColor
                    )
                }
            }

            if (plan.highLowerBackLoadCount >= 2) {
                NeonPillBadge(
                    text = "${plan.highLowerBackLoadCount}x hoge onderrugbelasting — let op herstel",
                    accentColor = HotCrimson,
                    icon = Icons.Rounded.WarningAmber
                )
            }
        }
    }
}
