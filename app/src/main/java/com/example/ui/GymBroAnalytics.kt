package com.example.ui

import com.example.data.model.Exercise
import com.example.data.model.MuscleGroup
import com.example.data.model.OverloadRiskLevel
import com.example.data.model.OverloadZone
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutPlanWithItems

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

object GymBroAnalytics {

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
