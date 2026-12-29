package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Weekday
import com.example.data.model.WorkoutPlanWithItems
import com.example.ui.WeeklyDayOverview
import com.example.ui.WeeklyDayStatus
import com.example.ui.WeeklyWorkoutOverview
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.OledBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoltLime
import com.example.ui.theme.VoltLimeDark

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeeklyWorkoutOverviewCard(
    overview: WeeklyWorkoutOverview,
    allPlans: List<WorkoutPlanWithItems>,
    onOpenPlan: (Long) -> Unit,
    onStartWorkout: (WorkoutPlanWithItems) -> Unit,
    onTogglePlanWeekday: (planId: Long, day: Weekday) -> Unit,
    modifier: Modifier = Modifier
) {
    val todayWeekday = remember(overview.days) {
        overview.days.firstOrNull { it.isToday }?.weekday ?: Weekday.MONDAY
    }
    var selectedDayName by rememberSaveable(todayWeekday.name) { mutableStateOf(todayWeekday.name) }
    val selectedDay = overview.days.firstOrNull { it.weekday.name == selectedDayName }
        ?: overview.days.firstOrNull { it.isToday }
        ?: overview.days.firstOrNull()

    val progressBadgeText = if (overview.plannedWorkoutDaysThisWeek > 0) {
        "${overview.completedWorkoutsThisWeek}/${overview.plannedWorkoutDaysThisWeek} voltooid"
    } else {
        "${overview.completedWorkoutsThisWeek} workout${if (overview.completedWorkoutsThisWeek == 1) "" else "s"}"
    }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("weekly_workout_overview_card"),
        accentColor = CyberCyan,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Header: Title + Week Range + Progress Badges (weight prevents badge clipping)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.weekly_overview_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (overview.weekRangeLabel.isNotBlank()) {
                            Text(
                                text = overview.weekRangeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    NeonPillBadge(
                        text = progressBadgeText,
                        accentColor = if (overview.completedWorkoutsThisWeek > 0) VoltLime else CyberCyan
                    )
                    if (overview.totalMinutesThisWeek > 0) {
                        NeonPillBadge(
                            text = "${overview.totalMinutesThisWeek}m",
                            accentColor = SafeEmerald
                        )
                    }
                }
            }

            // 7-Day Interactive Ma-Zo Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                overview.days.forEach { day ->
                    val isSelected = selectedDay?.weekday == day.weekday
                    WeekdayStripCell(
                        day = day,
                        isSelected = isSelected,
                        onClick = { selectedDayName = day.weekday.name },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Selected Day Details & 1-Tap Plan Linking
            if (selectedDay != null) {
                AnimatedContent(
                    targetState = selectedDay,
                    label = "selected_week_day_panel"
                ) { day ->
                    SelectedDayDetailPanel(
                        day = day,
                        allPlans = allPlans,
                        onOpenPlan = onOpenPlan,
                        onStartWorkout = onStartWorkout,
                        onTogglePlanWeekday = onTogglePlanWeekday
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekdayStripCell(
    day: WeeklyDayOverview,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColor = when (day.status) {
        WeeklyDayStatus.COMPLETED -> VoltLime
        WeeklyDayStatus.PLANNED -> CyberCyan
        WeeklyDayStatus.MISSED_PLANNED -> SolarAmber
        WeeklyDayStatus.REST -> MutedSlate
    }

    val containerColor = when {
        isSelected && day.status == WeeklyDayStatus.COMPLETED -> VoltLime.copy(alpha = 0.22f)
        isSelected -> CyberCyan.copy(alpha = 0.18f)
        day.status == WeeklyDayStatus.COMPLETED -> VoltLime.copy(alpha = 0.10f)
        day.status == WeeklyDayStatus.PLANNED -> CyberCyan.copy(alpha = 0.08f)
        else -> OledBlack.copy(alpha = 0.45f)
    }

    val borderColor = when {
        isSelected -> if (day.status == WeeklyDayStatus.COMPLETED) VoltLime else CyberCyan
        day.isToday -> VoltLime.copy(alpha = 0.85f)
        day.status == WeeklyDayStatus.COMPLETED -> VoltLime.copy(alpha = 0.5f)
        day.status == WeeklyDayStatus.PLANNED -> CyberCyan.copy(alpha = 0.35f)
        else -> GlassBorderBright.copy(alpha = 0.14f)
    }

    val borderWidth = if (isSelected || day.isToday) 1.4.dp else 1.dp

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 62.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .border(borderWidth, borderColor, RoundedCornerShape(14.dp))
            .testTag("week_day_cell_${day.weekday.name}")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = statusColor),
                onClick = onClick
            )
            .padding(vertical = 7.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = day.weekday.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 11.sp,
            fontWeight = if (day.isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
            color = when {
                day.isToday -> VoltLime
                isSelected -> PureWhite
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1
        )

        Text(
            text = day.dayOfMonth.toString(),
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 13.sp,
            fontWeight = if (day.isToday || isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = PureWhite,
            maxLines = 1
        )

        // Status indicator
        Box(
            modifier = Modifier.height(14.dp),
            contentAlignment = Alignment.Center
        ) {
            when (day.status) {
                WeeklyDayStatus.COMPLETED -> {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = stringResource(R.string.weekly_overview_completed_badge),
                        tint = VoltLime,
                        modifier = Modifier.size(14.dp)
                    )
                }
                WeeklyDayStatus.PLANNED, WeeklyDayStatus.MISSED_PLANNED -> {
                    val dotCount = day.scheduledPlans.size.coerceIn(1, 3)
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(dotCount) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                        }
                    }
                }
                WeeklyDayStatus.REST -> {
                    Box(
                        modifier = Modifier
                            .width(10.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(MutedSlate.copy(alpha = 0.4f))
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectedDayDetailPanel(
    day: WeeklyDayOverview,
    allPlans: List<WorkoutPlanWithItems>,
    onOpenPlan: (Long) -> Unit,
    onStartWorkout: (WorkoutPlanWithItems) -> Unit,
    onTogglePlanWeekday: (planId: Long, day: Weekday) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(OledBlack.copy(alpha = 0.52f))
            .border(1.dp, GlassBorderBright.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Day title row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (day.isToday) {
                    "${day.weekday.fullName} ${day.dayOfMonth} • Vandaag"
                } else {
                    "${day.weekday.fullName} ${day.dayOfMonth}"
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            when (day.status) {
                WeeklyDayStatus.COMPLETED -> NeonPillBadge(
                    text = stringResource(R.string.weekly_overview_completed_badge),
                    accentColor = VoltLime,
                    icon = Icons.Rounded.Check
                )
                WeeklyDayStatus.PLANNED -> NeonPillBadge(
                    text = stringResource(R.string.weekly_overview_planned_badge),
                    accentColor = CyberCyan
                )
                WeeklyDayStatus.MISSED_PLANNED -> NeonPillBadge(
                    text = "Niet gelogd",
                    accentColor = SolarAmber
                )
                WeeklyDayStatus.REST -> NeonPillBadge(
                    text = stringResource(R.string.weekly_overview_rest_day),
                    accentColor = MutedSlate,
                    icon = Icons.Rounded.SelfImprovement
                )
            }
        }

        // Completed sessions on this day
        day.completedSessions.forEach { session ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SafeEmerald.copy(alpha = 0.12f))
                    .border(1.dp, SafeEmerald.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = VoltLime,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.planName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${session.durationMinutes} min • ${session.totalCompletedSets} sets • ${session.totalVolumeKg.toInt()} kg",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = VoltLime
                    )
                }
            }
        }

        // Scheduled plans for this weekday
        if (day.scheduledPlans.isNotEmpty()) {
            day.scheduledPlans.forEach { plan ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassSurfaceElevated.copy(alpha = 0.65f))
                        .border(1.dp, CyberCyan.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = plan.name,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "${plan.totalSets} sets • ~${plan.estimatedMinutes}m (incl. ${plan.estimatedRestMinutes}m rust)",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { onOpenPlan(plan.id) },
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("week_open_plan_${plan.id}")
                    ) {
                        Text(
                            text = stringResource(R.string.weekly_overview_open_cta),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (plan.items.isNotEmpty()) {
                        Button(
                            onClick = { onStartWorkout(plan) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VoltLime,
                                contentColor = VoltLimeDark
                            ),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("week_start_plan_${plan.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = stringResource(R.string.weekly_overview_start_cta),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        } else if (day.completedSessions.isEmpty()) {
            Text(
                text = stringResource(R.string.weekly_overview_no_plans_day),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Quick 1-tap plan assignment chips for this weekday
        if (allPlans.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = stringResource(R.string.weekly_overview_assign_label, day.weekday.fullName),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allPlans.forEach { plan ->
                        val assigned = day.weekday in plan.scheduledDays
                        LiquidGlassChip(
                            label = plan.name,
                            selected = assigned,
                            accentColor = if (assigned) VoltLime else CyberCyan,
                            leadingIcon = if (assigned) Icons.Rounded.Check else null,
                            onClick = { onTogglePlanWeekday(plan.id, day.weekday) },
                            modifier = Modifier.testTag("week_assign_${day.weekday.name}_${plan.id}")
                        )
                    }
                }
            }
        }
    }
}
