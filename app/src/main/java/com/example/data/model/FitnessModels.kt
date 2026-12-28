package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.HotCrimson
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoltLime

enum class MuscleGroup(val displayName: String) {
    CHEST("Borst"),
    BACK("Rug"),
    LEGS("Benen"),
    SHOULDERS("Schouders"),
    BICEPS("Biceps"),
    TRICEPS("Triceps"),
    GLUTES("Billen"),
    CORE("Core");

    val accentColor: Color
        get() = when (this) {
            CHEST, TRICEPS -> VoltLime
            BACK, BICEPS -> CyberCyan
            LEGS -> ElectricIndigo
            SHOULDERS -> SolarAmber
            GLUTES -> HotCrimson
            CORE -> SafeEmerald
        }

    companion object {
        fun fromCode(code: String): MuscleGroup =
            entries.firstOrNull { it.name == code } ?: CHEST
    }
}

enum class OverloadZone(val displayName: String) {
    LOWER_BACK("Onderrug"),
    KNEES("Knieën"),
    SHOULDERS("Schoudergewricht"),
    WRISTS("Polsen"),
    ELBOWS("Ellebogen"),
    NECK("Nek & Bovenrug"),
    NONE("Geen verhoogd risico");

    companion object {
        fun fromCode(code: String): OverloadZone =
            entries.firstOrNull { it.name == code } ?: NONE
    }
}

enum class OverloadRiskLevel(val displayName: String) {
    LOW("Laag risico"),
    MODERATE("Matig risico"),
    HIGH("Hoog overbelastingsrisico");

    val color: Color
        get() = when (this) {
            LOW -> SafeEmerald
            MODERATE -> SolarAmber
            HIGH -> HotCrimson
        }

    companion object {
        fun fromCode(code: String): OverloadRiskLevel =
            entries.firstOrNull { it.name == code } ?: LOW
    }
}

enum class EquipmentVariation(val displayName: String, val shortLabel: String) {
    BARBELL("Barbell (Halterstang)", "Barbell"),
    DUMBBELL("Dumbbell", "Dumbbell"),
    KETTLEBELL("Kettlebell", "Kettlebell"),
    CABLE("Kabelmachine", "Kabel"),
    MACHINE("Krachtmachine", "Machine"),
    BODYWEIGHT("Lichaamsgewicht", "Bodyweight"),
    RESISTANCE_BAND("Weerstandsband", "Band");

    companion object {
        fun fromCode(code: String): EquipmentVariation =
            entries.firstOrNull { it.name == code } ?: DUMBBELL
    }
}

enum class AnimationMotionType {
    BENCH_PRESS,
    CHEST_FLY,
    PUSH_UP,
    DEADLIFT,
    BENT_OVER_ROW,
    PULL_UP,
    SEATED_ROW,
    SQUAT,
    LUNGE,
    LEG_PRESS,
    ROMANIAN_DEADLIFT,
    HIP_THRUST,
    OVERHEAD_PRESS,
    LATERAL_RAISE,
    FACE_PULL,
    BICEP_CURL,
    TRICEP_PUSHDOWN,
    TRICEP_DIP,
    CRUNCH,
    PLANK,
    HANGING_LEG_RAISE,
    KETTLEBELL_SWING,
    LEG_EXTENSION,
    LEG_CURL,
    CALF_RAISE,
    OVERHEAD_TRICEP_EXT,
    SHRUG,
    GLUTE_KICKBACK,
    SIDE_PLANK,
    EXTERNAL_ROTATION,
    FARMERS_CARRY,
    BIRD_DOG;

    companion object {
        fun fromCode(code: String): AnimationMotionType =
            entries.firstOrNull { it.name == code } ?: SQUAT
    }
}

data class ExerciseVariationInfo(
    val equipment: EquipmentVariation,
    val note: String
)

data class Exercise(
    val id: String,
    val name: String,
    val primaryMuscle: MuscleGroup,
    val secondaryMuscles: List<MuscleGroup>,
    val overloadZone: OverloadZone,
    val overloadLevel: OverloadRiskLevel,
    val overloadWarning: String,
    val safetyTip: String,
    val variations: List<ExerciseVariationInfo>,
    val steps: List<String>,
    val motionType: AnimationMotionType,
    val defaultSets: Int,
    val defaultReps: Int,
    val defaultWeightKg: Double,
    val defaultRestSeconds: Int,
    val isCustom: Boolean = false
) {
    val isLowerBackFriendly: Boolean
        get() = !(overloadZone == OverloadZone.LOWER_BACK && overloadLevel != OverloadRiskLevel.LOW)
}

data class WorkoutPlanItem(
    val id: Long,
    val planId: Long,
    val exercise: Exercise,
    val selectedVariation: EquipmentVariation,
    val sets: Int,
    val reps: Int,
    val weightKg: Double,
    val restSeconds: Int,
    val sortOrder: Int
)

data class WorkoutPlanWithItems(
    val id: Long,
    val name: String,
    val goal: String,
    val updatedAt: Long,
    val items: List<WorkoutPlanItem>
) {
    val totalSets: Int get() = items.sumOf { it.sets }
    val estimatedMinutes: Int
        get() = if (items.isEmpty()) 0 else {
            val seconds = items.sumOf { it.sets * (40 + it.restSeconds) }
            (seconds / 60).coerceAtLeast(5)
        }
    val highLowerBackLoadCount: Int
        get() = items.count {
            it.exercise.overloadZone == OverloadZone.LOWER_BACK &&
                it.exercise.overloadLevel == OverloadRiskLevel.HIGH
        }
    val targetedMuscles: List<MuscleGroup>
        get() = items.map { it.exercise.primaryMuscle }.distinct()
}

enum class Gender(val displayName: String) {
    MALE("Man"),
    FEMALE("Vrouw"),
    OTHER("Anders"),
    UNSPECIFIED("Zeg ik liever niet");

    companion object {
        fun fromCode(code: String): Gender =
            entries.firstOrNull { it.name == code } ?: UNSPECIFIED
    }
}

data class UserProfile(
    val gender: Gender = Gender.UNSPECIFIED,
    val age: Int = 25,
    val weightKg: Double = 75.0,
    val injuredZones: Set<OverloadZone> = emptySet(),
    val injuryNotes: String = "",
    val focusMuscles: Set<MuscleGroup> = emptySet(),
    val isConfigured: Boolean = false
) {
    fun conflictsWithInjury(exercise: Exercise): Boolean =
        exercise.overloadZone != OverloadZone.NONE && exercise.overloadZone in injuredZones

    fun matchesFocusMuscle(exercise: Exercise): Boolean =
        exercise.primaryMuscle in focusMuscles
}

data class LoggedSetEntry(
    val id: Long = 0L,
    val sessionId: Long = 0L,
    val exerciseId: String,
    val exerciseName: String,
    val variation: EquipmentVariation,
    val setNumber: Int,
    val reps: Int,
    val weightKg: Double,
    val completedAt: Long = System.currentTimeMillis(),
    val isWarmup: Boolean = false,
    val rpe: Int? = null
)

data class WorkoutSessionSummary(
    val id: Long,
    val planId: Long,
    val planName: String,
    val startedAt: Long,
    val completedAt: Long,
    val totalVolumeKg: Double,
    val totalCompletedSets: Int
) {
    val durationMinutes: Int
        get() = (((completedAt - startedAt) / 60_000L).toInt()).coerceAtLeast(1)
}

data class ExerciseProgressStats(
    val personalRecordKg: Double,
    val bestSetVolumeKg: Double,
    val totalLoggedSets: Int,
    val historyPoints: List<LoggedSetEntry>,
    val bestEstimated1RmKg: Double = 0.0
)

data class BodyWeightEntry(
    val id: Long = 0L,
    val weightKg: Double,
    val note: String = "",
    val recordedAt: Long = System.currentTimeMillis()
)

data class BrokenPrSummary(
    val exerciseId: String,
    val exerciseName: String,
    val newWeightKg: Double,
    val previousBestKg: Double,
    val newEstimated1RmKg: Double
)

data class CompletedWorkoutReport(
    val planName: String,
    val durationSeconds: Int,
    val workingSets: Int,
    val warmupSets: Int,
    val totalVolumeKg: Double,
    val brokenPrs: List<BrokenPrSummary>
)
