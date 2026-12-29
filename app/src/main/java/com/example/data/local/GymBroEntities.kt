package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.AnimationMotionType
import com.example.data.model.BodyWeightEntry
import com.example.data.model.EquipmentVariation
import com.example.data.model.Exercise
import com.example.data.model.ExerciseVariationInfo
import com.example.data.model.Gender
import com.example.data.model.LoggedSetEntry
import com.example.data.model.MuscleGroup
import com.example.data.model.OverloadRiskLevel
import com.example.data.model.OverloadZone
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutSessionSummary

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val primaryMuscle: String,
    val secondaryMuscles: String,
    val overloadZone: String,
    val overloadLevel: String,
    val overloadWarning: String,
    val safetyTip: String,
    val variationsData: String,
    val stepsData: String,
    val motionType: String,
    val defaultSets: Int,
    val defaultReps: Int,
    val defaultWeightKg: Double,
    val defaultRestSeconds: Int,
    val isCustom: Boolean = false
)

@Entity(tableName = "workout_plans")
data class WorkoutPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val goal: String,
    val updatedAt: Long = System.currentTimeMillis(),
    val scheduledDays: String = ""
)

@Entity(
    tableName = "workout_plan_exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("planId"), Index("exerciseId")]
)
data class WorkoutPlanExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val planId: Long,
    val exerciseId: String,
    val selectedVariation: String,
    val sets: Int,
    val reps: Int,
    val weightKg: Double,
    val restSeconds: Int,
    val sortOrder: Int
)

fun ExerciseEntity.toDomain(): Exercise {
    val parsedSecondary = secondaryMuscles
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { MuscleGroup.fromCode(it) }

    val parsedVariations = variationsData
        .split("|")
        .mapNotNull { entry ->
            val parts = entry.split("::")
            if (parts.size == 2) {
                ExerciseVariationInfo(
                    equipment = EquipmentVariation.fromCode(parts[0].trim()),
                    note = parts[1].trim()
                )
            } else {
                null
            }
        }

    val parsedSteps = stepsData
        .split("|")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    return Exercise(
        id = id,
        name = name,
        primaryMuscle = MuscleGroup.fromCode(primaryMuscle),
        secondaryMuscles = parsedSecondary,
        overloadZone = OverloadZone.fromCode(overloadZone),
        overloadLevel = OverloadRiskLevel.fromCode(overloadLevel),
        overloadWarning = overloadWarning,
        safetyTip = safetyTip,
        variations = parsedVariations,
        steps = parsedSteps,
        motionType = AnimationMotionType.fromCode(motionType),
        defaultSets = defaultSets,
        defaultReps = defaultReps,
        defaultWeightKg = defaultWeightKg,
        defaultRestSeconds = defaultRestSeconds,
        isCustom = isCustom
    )
}

fun Exercise.toEntity(): ExerciseEntity = ExerciseEntity(
    id = id,
    name = name.trim(),
    primaryMuscle = primaryMuscle.name,
    secondaryMuscles = secondaryMuscles.joinToString(",") { it.name },
    overloadZone = overloadZone.name,
    overloadLevel = overloadLevel.name,
    overloadWarning = overloadWarning.trim(),
    safetyTip = safetyTip.trim(),
    variationsData = variations.joinToString("|") { "${it.equipment.name}::${it.note.trim()}" },
    stepsData = steps.joinToString("|") { it.trim() },
    motionType = motionType.name,
    defaultSets = defaultSets.coerceIn(1, 20),
    defaultReps = defaultReps.coerceIn(1, 100),
    defaultWeightKg = defaultWeightKg.coerceIn(0.0, 500.0),
    defaultRestSeconds = defaultRestSeconds.coerceIn(15, 600),
    isCustom = isCustom
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val gender: String,
    val age: Int,
    val weightKg: Double,
    val injuredZones: String,
    val injuryNotes: String,
    val focusMuscles: String,
    val updatedAt: Long = System.currentTimeMillis()
)

fun UserProfileEntity.toDomain(): UserProfile {
    val parsedInjuries = injuredZones
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { OverloadZone.fromCode(it) }
        .filter { it != OverloadZone.NONE }
        .toSet()

    val parsedFocus = focusMuscles
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { MuscleGroup.fromCode(it) }
        .toSet()

    return UserProfile(
        gender = Gender.fromCode(gender),
        age = age,
        weightKg = weightKg,
        injuredZones = parsedInjuries,
        injuryNotes = injuryNotes,
        focusMuscles = parsedFocus,
        isConfigured = true
    )
}

fun UserProfile.toEntity(): UserProfileEntity = UserProfileEntity(
    id = 1,
    gender = gender.name,
    age = age.coerceIn(12, 110),
    weightKg = weightKg.coerceIn(30.0, 250.0),
    injuredZones = injuredZones.filter { it != OverloadZone.NONE }.joinToString(",") { it.name },
    injuryNotes = injuryNotes.trim(),
    focusMuscles = focusMuscles.joinToString(",") { it.name },
    updatedAt = System.currentTimeMillis()
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val planId: Long,
    val planName: String,
    val startedAt: Long,
    val completedAt: Long,
    val totalVolumeKg: Double,
    val totalCompletedSets: Int
)

@Entity(
    tableName = "workout_set_logs",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("exerciseId")]
)
data class WorkoutSetLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sessionId: Long,
    val exerciseId: String,
    val exerciseName: String,
    val variation: String,
    val setNumber: Int,
    val reps: Int,
    val weightKg: Double,
    val completedAt: Long,
    val isWarmup: Boolean = false,
    val rpe: Int? = null
)

@Entity(
    tableName = "body_weight_logs",
    indices = [Index("recordedAt")]
)
data class BodyWeightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val weightKg: Double,
    val note: String = "",
    val recordedAt: Long
)

fun WorkoutSessionEntity.toDomain(): WorkoutSessionSummary = WorkoutSessionSummary(
    id = id,
    planId = planId,
    planName = planName,
    startedAt = startedAt,
    completedAt = completedAt,
    totalVolumeKg = totalVolumeKg,
    totalCompletedSets = totalCompletedSets
)

fun WorkoutSetLogEntity.toDomain(): LoggedSetEntry = LoggedSetEntry(
    id = id,
    sessionId = sessionId,
    exerciseId = exerciseId,
    exerciseName = exerciseName,
    variation = EquipmentVariation.fromCode(variation),
    setNumber = setNumber,
    reps = reps,
    weightKg = weightKg,
    completedAt = completedAt,
    isWarmup = isWarmup,
    rpe = rpe
)

fun BodyWeightLogEntity.toDomain(): BodyWeightEntry = BodyWeightEntry(
    id = id,
    weightKg = weightKg,
    note = note,
    recordedAt = recordedAt
)

fun BodyWeightEntry.toEntity(): BodyWeightLogEntity = BodyWeightLogEntity(
    id = id,
    weightKg = weightKg.coerceIn(30.0, 250.0),
    note = note.trim(),
    recordedAt = recordedAt
)
