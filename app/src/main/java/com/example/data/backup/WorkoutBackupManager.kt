package com.example.data.backup

import com.example.data.local.BodyWeightLogEntity
import com.example.data.local.ExerciseEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WorkoutPlanEntity
import com.example.data.local.WorkoutPlanExerciseEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetLogEntity
import com.example.ui.theme.CustomThemeBase
import com.example.ui.theme.CustomThemeColors
import com.example.ui.theme.GymBroThemePreset
import com.example.ui.theme.GymBroThemeState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

data class BackupPlanItemDto(
    val exerciseId: String,
    val selectedVariation: String,
    val sets: Int,
    val reps: Int,
    val weightKg: Double,
    val restSeconds: Int,
    val sortOrder: Int
)

data class BackupPlanDto(
    val name: String,
    val goal: String,
    val updatedAt: Long,
    val items: List<BackupPlanItemDto>,
    val scheduledDays: List<String> = emptyList()
)

data class BackupSetLogDto(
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

data class BackupSessionDto(
    val planId: Long,
    val planName: String,
    val startedAt: Long,
    val completedAt: Long,
    val totalVolumeKg: Double,
    val totalCompletedSets: Int,
    val setLogs: List<BackupSetLogDto>
)

data class BackupBodyWeightDto(
    val weightKg: Double,
    val note: String = "",
    val recordedAt: Long
)

data class BackupThemeDto(
    val presetName: String,
    val customBaseName: String,
    val primaryArgb: Int,
    val secondaryArgb: Int,
    val tertiaryArgb: Int
)

data class GymBroBackupSnapshot(
    val schemaVersion: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val userProfile: UserProfileEntity? = null,
    val customExercises: List<ExerciseEntity> = emptyList(),
    val plans: List<BackupPlanDto> = emptyList(),
    val sessions: List<BackupSessionDto> = emptyList(),
    val bodyWeightLogs: List<BackupBodyWeightDto> = emptyList(),
    val theme: BackupThemeDto? = null
)

object GymBroBackupSerializer {

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val adapter by lazy {
        moshi.adapter(GymBroBackupSnapshot::class.java).indent("  ")
    }

    fun toJson(snapshot: GymBroBackupSnapshot): String = adapter.toJson(snapshot)

    fun fromJson(rawJson: String): GymBroBackupSnapshot {
        val parsed = adapter.fromJson(rawJson)
            ?: throw IllegalArgumentException("Ongeldig of leeg GymBro back-upbestand.")
        if (parsed.schemaVersion < 1) {
            throw IllegalArgumentException("Niet-ondersteunde GymBro back-upversie.")
        }
        return parsed
    }

    fun buildThemeDto(themeState: GymBroThemeState): BackupThemeDto = BackupThemeDto(
        presetName = themeState.preset.name,
        customBaseName = themeState.customColors.baseStyle.name,
        primaryArgb = themeState.customColors.primaryArgb,
        secondaryArgb = themeState.customColors.secondaryArgb,
        tertiaryArgb = themeState.customColors.tertiaryArgb
    )

    fun restoreThemeState(dto: BackupThemeDto): GymBroThemeState = GymBroThemeState(
        preset = GymBroThemePreset.fromCode(dto.presetName),
        customColors = CustomThemeColors(
            baseStyle = CustomThemeBase.fromCode(dto.customBaseName),
            primaryArgb = dto.primaryArgb,
            secondaryArgb = dto.secondaryArgb,
            tertiaryArgb = dto.tertiaryArgb
        )
    )

    fun buildPlanDtos(
        plans: List<WorkoutPlanEntity>,
        allItems: List<WorkoutPlanExerciseEntity>
    ): List<BackupPlanDto> {
        val byPlan = allItems.groupBy { it.planId }
        return plans.map { plan ->
            BackupPlanDto(
                name = plan.name,
                goal = plan.goal,
                updatedAt = plan.updatedAt,
                scheduledDays = plan.scheduledDays
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() },
                items = byPlan[plan.id].orEmpty().sortedBy { it.sortOrder }.map { item ->
                    BackupPlanItemDto(
                        exerciseId = item.exerciseId,
                        selectedVariation = item.selectedVariation,
                        sets = item.sets,
                        reps = item.reps,
                        weightKg = item.weightKg,
                        restSeconds = item.restSeconds,
                        sortOrder = item.sortOrder
                    )
                }
            )
        }
    }

    fun buildSessionDtos(
        sessions: List<WorkoutSessionEntity>,
        allLogs: List<WorkoutSetLogEntity>
    ): List<BackupSessionDto> {
        val bySession = allLogs.groupBy { it.sessionId }
        return sessions.map { session ->
            BackupSessionDto(
                planId = session.planId,
                planName = session.planName,
                startedAt = session.startedAt,
                completedAt = session.completedAt,
                totalVolumeKg = session.totalVolumeKg,
                totalCompletedSets = session.totalCompletedSets,
                setLogs = bySession[session.id].orEmpty().map { log ->
                    BackupSetLogDto(
                        exerciseId = log.exerciseId,
                        exerciseName = log.exerciseName,
                        variation = log.variation,
                        setNumber = log.setNumber,
                        reps = log.reps,
                        weightKg = log.weightKg,
                        completedAt = log.completedAt,
                        isWarmup = log.isWarmup,
                        rpe = log.rpe
                    )
                }
            )
        }
    }

    fun buildBodyWeightDtos(logs: List<BodyWeightLogEntity>): List<BackupBodyWeightDto> =
        logs.map { BackupBodyWeightDto(it.weightKg, it.note, it.recordedAt) }
}
