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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.material3.ExtendedFloatingActionButton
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
import com.example.data.model.WorkoutPlanWithItems
import com.example.data.model.WorkoutSessionSummary
import com.example.ui.MuscleVolumeSummary
import com.example.ui.components.DeletePlanConfirmDialog
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.NeonPillBadge
import com.example.ui.components.PlanEditorDialog
import com.example.ui.components.RecentWorkoutsCard
import com.example.ui.components.WeeklyMuscleVolumeCard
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
    weeklyVolumes: List<MuscleVolumeSummary>,
    recentSessions: List<WorkoutSessionSummary>,
    onOpenPlan: (Long) -> Unit,
    onCreatePlan: (name: String, goal: String, onCreated: (Long) -> Unit) -> Unit,
    onUpdatePlan: (planId: Long, name: String, goal: String) -> Unit,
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Liquid Glass Hero Banner
            item(key = "hero_header") {
                GymBroHeroHeader(
                    planCount = plans.size,
                    exerciseCount = totalExercisesInDb,
                    onExploreCatalog = onOpenCatalog,
                    onOpenThemePicker = onOpenThemePicker
                )
            }

            item(key = "section_title") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.plans_title),
                        style = MaterialTheme.typography.headlineMedium,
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

        // High-contrast Electric Volt FAB
        ExtendedFloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = VoltLime,
            contentColor = VoltLimeDark,
            shape = RoundedCornerShape(50),
            icon = { Icon(imageVector = Icons.Rounded.Add, contentDescription = null) },
            text = {
                Text(
                    text = stringResource(R.string.plans_new_button),
                    fontWeight = FontWeight.Bold
                )
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
                .testTag("create_plan_fab")
        )
    }

    if (showCreateDialog) {
        PlanEditorDialog(
            title = stringResource(R.string.plans_create_dialog_title),
            onDismiss = { showCreateDialog = false },
            onSave = { name, goal ->
                showCreateDialog = false
                onCreatePlan(name, goal) { createdId ->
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
            onDismiss = { editingPlan = null },
            onSave = { name, goal ->
                onUpdatePlan(target.id, name, goal)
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
            .height(178.dp)
            .clip(RoundedCornerShape(26.dp))
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        VoltLime.copy(alpha = 0.55f),
                        GlassBorderBright.copy(alpha = 0.25f),
                        CyberCyan.copy(alpha = 0.45f)
                    )
                ),
                RoundedCornerShape(26.dp)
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
                            PureOledBlack.copy(alpha = 0.42f),
                            PureOledBlack.copy(alpha = 0.72f),
                            PureOledBlack.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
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
                        style = MaterialTheme.typography.displaySmall,
                        color = PureStageWhite
                    )
                    Text(
                        text = "BRO",
                        style = MaterialTheme.typography.displaySmall,
                        color = VoltLime
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                        modifier = Modifier
                            .size(40.dp)
                            .defaultMinSize(48.dp, 48.dp)
                            .clip(CircleShape)
                            .background(PureStageWhite.copy(alpha = 0.14f))
                            .border(1.dp, VoltLime.copy(alpha = 0.55f), CircleShape)
                            .testTag("hero_theme_picker_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = stringResource(R.string.cd_open_theme_picker),
                            tint = VoltLime,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.plans_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = PureStageWhite.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        HeroMiniStat(value = planCount.toString(), label = "Schema's", color = VoltLime)
                        HeroMiniStat(value = "3D", label = "Spiermodel", color = CyberCyan)
                        HeroMiniStat(value = "100%", label = "Offline", color = PureStageWhite)
                    }
                }

                Button(
                    onClick = onExploreCatalog,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PureStageWhite.copy(alpha = 0.14f),
                        contentColor = PureStageWhite
                    ),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("hero_explore_exercises")
                ) {
                    Text(
                        text = "Catalogus",
                        style = MaterialTheme.typography.labelLarge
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
            fontSize = 16.sp,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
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
                        text = plan.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )
                    if (plan.goal.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = plan.goal,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row {
                    IconButton(
                        onClick = onDuplicate,
                        modifier = Modifier
                            .size(42.dp)
                            .defaultMinSize(48.dp, 48.dp)
                            .testTag("duplicate_plan_${plan.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.cd_duplicate_plan),
                            tint = VoltLime,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(42.dp)
                            .defaultMinSize(48.dp, 48.dp)
                            .testTag("edit_plan_${plan.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.cd_edit_plan),
                            tint = CyberCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(42.dp)
                            .defaultMinSize(48.dp, 48.dp)
                            .testTag("delete_plan_${plan.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_plan),
                            tint = HotCrimson,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Metrics row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeonPillBadge(
                    text = "${plan.items.size} oefeningen",
                    accentColor = VoltLime
                )
                NeonPillBadge(
                    text = "${plan.totalSets} sets",
                    accentColor = CyberCyan
                )
                if (plan.estimatedMinutes > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "~${plan.estimatedMinutes} min",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (plan.targetedMuscles.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    plan.targetedMuscles.forEach { muscle ->
                        NeonPillBadge(
                            text = muscle.displayName,
                            accentColor = muscle.accentColor
                        )
                    }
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
