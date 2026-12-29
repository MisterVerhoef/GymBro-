package com.example.ui

import com.example.data.model.BrokenPrSummary
import com.example.data.model.Exercise
import com.example.data.model.LoggedSetEntry
import com.example.data.model.MuscleGroup
import com.example.data.model.OverloadRiskLevel
import com.example.data.model.OverloadZone
import com.example.data.model.UserProfile
import com.example.data.model.Weekday
import com.example.data.model.WorkoutPlanWithItems
import com.example.data.model.WorkoutSessionSummary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class MuscleVolumeSummary(
    val muscle: MuscleGroup,
    val plannedSets: Int,
    val targetSets: Int,
    val isFocusMuscle: Boolean
) {
    val progress: Float
        get() = (plannedSets.toFloat() / targetSets.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val needsMoreVolume: Boolean
        get() = isFocusMuscle && plannedSets < targetSets
}

data class OverloadSuggestion(
    val previousWeightKg: Double,
    val previousReps: Int,
    val previousRpe: Int?,
    val suggestedWeightKg: Double,
    val suggestedReps: Int,
    val recommendationLabel: String
)

data class PlateBreakdown(
    val barWeightKg: Double,
    val targetWeightKg: Double,
    val achievedWeightKg: Double,
    val platesPerSide: List<Double>,
    val remainderPerSideKg: Double
)

data class HeatmapDayCell(
    val dayKey: Long,
    val workoutCount: Int,
    val isToday: Boolean
)

data class WorkoutConsistencySummary(
    val currentDayStreak: Int,
    val activeWeeksStreak: Int,
    val workoutsLast7Days: Int,
    val totalWorkouts: Int,
    val heatmapDays: List<HeatmapDayCell>
)

enum class WeeklyDayStatus {
    COMPLETED,
    PLANNED,
    MISSED_PLANNED,
    REST
}

data class WeeklyDayOverview(
    val weekday: Weekday,
    val dayStartMillis: Long,
    val dayOfMonth: Int,
    val isToday: Boolean,
    val isPast: Boolean,
    val scheduledPlans: List<WorkoutPlanWithItems>,
    val completedSessions: List<WorkoutSessionSummary>
) {
    val status: WeeklyDayStatus
        get() = when {
            completedSessions.isNotEmpty() -> WeeklyDayStatus.COMPLETED
            scheduledPlans.isNotEmpty() && isPast && !isToday -> WeeklyDayStatus.MISSED_PLANNED
            scheduledPlans.isNotEmpty() -> WeeklyDayStatus.PLANNED
            else -> WeeklyDayStatus.REST
        }
}

data class WeeklyWorkoutOverview(
    val weekRangeLabel: String,
    val days: List<WeeklyDayOverview>,
    val completedWorkoutsThisWeek: Int,
    val plannedWorkoutDaysThisWeek: Int,
    val completedPlannedDaysThisWeek: Int,
    val totalMinutesThisWeek: Int,
    val totalSetsThisWeek: Int
)

object GymBroAnalytics {

    val STANDARD_METRIC_PLATES_KG = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)

    /**
     * Epley estimated 1-Rep Max formula (returns 0.0 for bodyweight/0kg or invalid reps).
     */
    fun calculateEstimated1Rm(weightKg: Double, reps: Int): Double {
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        if (reps == 1) return weightKg
        val raw = weightKg * (1.0 + reps / 30.0)
        return (raw * 10.0).roundToInt() / 10.0
    }

    /**
     * Computes standard metric barbell plates needed on EACH side of the bar.
     */
    fun calculateBarbellPlates(
        targetWeightKg: Double,
        barWeightKg: Double = 20.0,
        availablePlates: List<Double> = STANDARD_METRIC_PLATES_KG
    ): PlateBreakdown {
        val safeBar = barWeightKg.coerceAtLeast(0.0)
        val safeTarget = targetWeightKg.coerceAtLeast(0.0)
        if (safeTarget <= safeBar) {
            return PlateBreakdown(
                barWeightKg = safeBar,
                targetWeightKg = safeTarget,
                achievedWeightKg = safeBar,
                platesPerSide = emptyList(),
                remainderPerSideKg = 0.0
            )
        }

        var remainingPerSide = (safeTarget - safeBar) / 2.0
        val plates = mutableListOf<Double>()
        for (plate in availablePlates.sortedDescending()) {
            if (plate <= 0.0) continue
            while (remainingPerSide + 0.001 >= plate) {
                plates.add(plate)
                remainingPerSide -= plate
            }
        }
        val cleanRemainder = if (remainingPerSide < 0.01) 0.0 else (remainingPerSide * 100.0).roundToInt() / 100.0
        val achieved = safeBar + plates.sum() * 2.0
        return PlateBreakdown(
            barWeightKg = safeBar,
            targetWeightKg = safeTarget,
            achievedWeightKg = (achieved * 100.0).roundToInt() / 100.0,
            platesPerSide = plates,
            remainderPerSideKg = cleanRemainder
        )
    }

    /**
     * Computes a practical progressive overload target from the exercise's previous logged working sets.
     */
    fun computeOverloadSuggestion(exerciseLogs: List<LoggedSetEntry>): OverloadSuggestion? {
        val workingSets = exerciseLogs.filter { !it.isWarmup }
        if (workingSets.isEmpty()) return null

        val latestSessionId = workingSets.maxByOrNull { it.completedAt }?.sessionId ?: return null
        val lastSessionSets = workingSets.filter { it.sessionId == latestSessionId }
        val topSet = lastSessionSets.maxWithOrNull(
            compareBy<LoggedSetEntry> { it.weightKg }.thenBy { it.reps }
        ) ?: return null

        val avgRpe = lastSessionSets.mapNotNull { it.rpe }.takeIf { it.isNotEmpty() }?.average()
        val prevWeight = topSet.weightKg
        val prevReps = topSet.reps

        return when {
            prevWeight <= 0.0 -> {
                val nextReps = (prevReps + 1).coerceAtMost(50)
                OverloadSuggestion(
                    previousWeightKg = 0.0,
                    previousReps = prevReps,
                    previousRpe = topSet.rpe,
                    suggestedWeightKg = 0.0,
                    suggestedReps = nextReps,
                    recommendationLabel = "+1 rep proberen"
                )
            }
            avgRpe != null && avgRpe >= 9.0 -> {
                OverloadSuggestion(
                    previousWeightKg = prevWeight,
                    previousReps = prevReps,
                    previousRpe = topSet.rpe,
                    suggestedWeightKg = prevWeight,
                    suggestedReps = prevReps,
                    recommendationLabel = "Zelfde gewicht • vorm verfijnen (RPE ${avgRpe.roundToInt()})"
                )
            }
            (avgRpe != null && avgRpe <= 7.5) || prevReps >= 12 -> {
                val increment = if (prevWeight >= 40.0) 2.5 else 1.25
                val nextWeight = prevWeight + increment
                OverloadSuggestion(
                    previousWeightKg = prevWeight,
                    previousReps = prevReps,
                    previousRpe = topSet.rpe,
                    suggestedWeightKg = nextWeight,
                    suggestedReps = prevReps,
                    recommendationLabel = "+${formatCompactWeight(increment)} kg overload"
                )
            }
            else -> {
                val nextReps = (prevReps + 1).coerceAtMost(30)
                OverloadSuggestion(
                    previousWeightKg = prevWeight,
                    previousReps = prevReps,
                    previousRpe = topSet.rpe,
                    suggestedWeightKg = prevWeight,
                    suggestedReps = nextReps,
                    recommendationLabel = "+1 rep overload"
                )
            }
        }
    }

    /**
     * Detects newly broken weight or estimated 1RM personal records from a completed session.
     */
    fun detectBrokenPrs(
        completedSets: List<LoggedSetEntry>,
        historicalLogs: List<LoggedSetEntry>
    ): List<BrokenPrSummary> {
        val workingCompleted = completedSets.filter { !it.isWarmup && it.weightKg > 0.0 }
        if (workingCompleted.isEmpty()) return emptyList()

        val histByExercise = historicalLogs
            .filter { !it.isWarmup }
            .groupBy { it.exerciseId }

        val broken = mutableListOf<BrokenPrSummary>()
        workingCompleted.groupBy { it.exerciseId }.forEach { (exerciseId, newSets) ->
            val oldSets = histByExercise[exerciseId].orEmpty()
            val prevBestWeight = oldSets.maxOfOrNull { it.weightKg } ?: 0.0
            val prevBest1Rm = oldSets.maxOfOrNull { calculateEstimated1Rm(it.weightKg, it.reps) } ?: 0.0

            val newBestWeight = newSets.maxOf { it.weightKg }
            val newBest1Rm = newSets.maxOf { calculateEstimated1Rm(it.weightKg, it.reps) }

            val beatWeight = newBestWeight > prevBestWeight + 0.01
            val beat1Rm = newBest1Rm > prevBest1Rm + 0.2

            if (beatWeight || beat1Rm) {
                broken.add(
                    BrokenPrSummary(
                        exerciseId = exerciseId,
                        exerciseName = newSets.first().exerciseName,
                        newWeightKg = newBestWeight,
                        previousBestKg = prevBestWeight,
                        newEstimated1RmKg = newBest1Rm
                    )
                )
            }
        }
        return broken.sortedByDescending { it.newWeightKg - it.previousBestKg }
    }

    /**
     * Builds an 84-day (12-week) workout heatmap and streak metrics from logged sessions.
     */
    fun computeWorkoutConsistency(
        sessions: List<WorkoutSessionSummary>,
        nowMillis: Long = System.currentTimeMillis(),
        totalDays: Int = 84
    ): WorkoutConsistencySummary {
        val countsByDay = mutableMapOf<Long, Int>()
        sessions.forEach { session ->
            val key = toDayStartMillis(session.completedAt)
            countsByDay[key] = (countsByDay[key] ?: 0) + 1
        }

        val todayKey = toDayStartMillis(nowMillis)
        val cal = Calendar.getInstance().apply { timeInMillis = todayKey }
        val heatmap = MutableList(totalDays) { index ->
            val daysAgo = (totalDays - 1) - index
            val dayCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
            val key = toDayStartMillis(dayCal.timeInMillis)
            HeatmapDayCell(
                dayKey = key,
                workoutCount = countsByDay[key] ?: 0,
                isToday = daysAgo == 0
            )
        }

        // Consecutive day streak (allows today not yet trained if yesterday was trained)
        var dayStreak = 0
        var checkOffset = if ((countsByDay[todayKey] ?: 0) > 0) 0 else 1
        while (checkOffset < 365) {
            val dCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -checkOffset) }
            val key = toDayStartMillis(dCal.timeInMillis)
            if ((countsByDay[key] ?: 0) > 0) {
                dayStreak++
                checkOffset++
            } else {
                break
            }
        }

        // Consecutive active weeks (at least 1 workout in a 7-day rolling week block)
        var activeWeeks = 0
        for (weekIdx in 0 until 12) {
            var countInWeek = 0
            for (d in 0 until 7) {
                val daysAgo = weekIdx * 7 + d
                val dCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
                countInWeek += countsByDay[toDayStartMillis(dCal.timeInMillis)] ?: 0
            }
            if (countInWeek > 0) {
                activeWeeks++
            } else if (weekIdx > 0) {
                break
            }
        }

        val last7DaysCount = heatmap.takeLast(7).sumOf { it.workoutCount }

        return WorkoutConsistencySummary(
            currentDayStreak = dayStreak,
            activeWeeksStreak = activeWeeks,
            workoutsLast7Days = last7DaysCount,
            totalWorkouts = sessions.size,
            heatmapDays = heatmap
        )
    }

    /**
     * Builds the Monday-to-Sunday weekly workout schedule & progress overview for the current week.
     */
    fun computeWeeklyOverview(
        plans: List<WorkoutPlanWithItems>,
        sessions: List<WorkoutSessionSummary>,
        nowMillis: Long = System.currentTimeMillis()
    ): WeeklyWorkoutOverview {
        val todayStart = toDayStartMillis(nowMillis)
        val todayCal = Calendar.getInstance().apply { timeInMillis = todayStart }
        val todayWeekday = Weekday.fromCalendarDay(todayCal.get(Calendar.DAY_OF_WEEK))
        val mondayOffset = -todayWeekday.ordinal

        val mondayCal = (todayCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, mondayOffset)
        }
        val mondayStart = toDayStartMillis(mondayCal.timeInMillis)
        val sundayCal = (mondayCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 6)
        }

        val sessionsByDay = sessions.groupBy { toDayStartMillis(it.completedAt) }
        val days = Weekday.entries.mapIndexed { idx, weekday ->
            val dayCal = (mondayCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, idx)
            }
            val dayStart = toDayStartMillis(dayCal.timeInMillis)
            val scheduled = plans.filter { weekday in it.scheduledDays }
            val completed = sessionsByDay[dayStart].orEmpty().sortedByDescending { it.completedAt }
            WeeklyDayOverview(
                weekday = weekday,
                dayStartMillis = dayStart,
                dayOfMonth = dayCal.get(Calendar.DAY_OF_MONTH),
                isToday = dayStart == todayStart,
                isPast = dayStart < todayStart,
                scheduledPlans = scheduled,
                completedSessions = completed
            )
        }

        val weekSessions = days.flatMap { it.completedSessions }
        val plannedDaysCount = days.count { it.scheduledPlans.isNotEmpty() }
        val completedPlannedCount = days.count {
            it.scheduledPlans.isNotEmpty() && it.completedSessions.isNotEmpty()
        }
        val totalMinutes = weekSessions.sumOf { it.durationMinutes }
        val totalSets = weekSessions.sumOf { it.totalCompletedSets }

        val labelFormat = SimpleDateFormat("d MMM", Locale.forLanguageTag("nl-NL"))
        val rangeLabel = "${labelFormat.format(Date(mondayStart))} – ${labelFormat.format(Date(sundayCal.timeInMillis))}"

        return WeeklyWorkoutOverview(
            weekRangeLabel = rangeLabel,
            days = days,
            completedWorkoutsThisWeek = weekSessions.size,
            plannedWorkoutDaysThisWeek = plannedDaysCount,
            completedPlannedDaysThisWeek = completedPlannedCount,
            totalMinutesThisWeek = totalMinutes,
            totalSetsThisWeek = totalSets
        )
    }

    private fun toDayStartMillis(timestamp: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    private fun formatCompactWeight(weight: Double): String =
        if (weight % 1.0 == 0.0) weight.toInt().toString() else weight.toString()

    /**
     * Finds safer exercises targeting the same primary muscle group that do NOT conflict
     * with the user's injured zones or the current exercise's problematic overload zone.
     */
    fun findSafeAlternatives(
        exercise: Exercise,
        catalog: List<Exercise>,
        profile: UserProfile
    ): List<Exercise> {
        val avoidedZones = buildSet {
            addAll(profile.injuredZones)
            if (exercise.overloadZone != OverloadZone.NONE && exercise.overloadLevel != OverloadRiskLevel.LOW) {
                add(exercise.overloadZone)
            }
        }

        return catalog
            .filter { candidate ->
                candidate.id != exercise.id &&
                    candidate.primaryMuscle == exercise.primaryMuscle &&
                    !profile.conflictsWithInjury(candidate) &&
                    (candidate.overloadZone == OverloadZone.NONE ||
                        candidate.overloadZone !in avoidedZones ||
                        candidate.overloadLevel.ordinal < exercise.overloadLevel.ordinal)
            }
            .sortedWith(
                compareBy<Exercise>(
                    { it.overloadLevel.ordinal },
                    { !it.isLowerBackFriendly },
                    { it.name }
                )
            )
    }

    /**
     * Computes planned weekly set volume per muscle group across all workout plans,
     * applying a higher target (14 sets) for user focus muscles vs standard (10 sets).
     */
    fun calculateWeeklyMuscleVolume(
        plans: List<WorkoutPlanWithItems>,
        profile: UserProfile
    ): List<MuscleVolumeSummary> {
        val primarySetCounts = mutableMapOf<MuscleGroup, Int>()
        plans.forEach { plan ->
            plan.items.forEach { item ->
                val primary = item.exercise.primaryMuscle
                primarySetCounts[primary] = (primarySetCounts[primary] ?: 0) + item.sets
            }
        }

        return MuscleGroup.entries
            .map { muscle ->
                val isFocus = muscle in profile.focusMuscles
                MuscleVolumeSummary(
                    muscle = muscle,
                    plannedSets = primarySetCounts[muscle] ?: 0,
                    targetSets = if (isFocus) 14 else 10,
                    isFocusMuscle = isFocus
                )
            }
            .sortedWith(
                compareByDescending<MuscleVolumeSummary> { it.isFocusMuscle }
                    .thenByDescending { it.plannedSets }
            )
    }
}
