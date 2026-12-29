package com.example.data.repository

import com.example.data.backup.GymBroBackupSerializer
import com.example.data.backup.GymBroBackupSnapshot
import com.example.data.local.BodyWeightDao
import com.example.data.local.BodyWeightLogEntity
import com.example.data.local.ExerciseCatalogSeeder
import com.example.data.local.ExerciseDao
import com.example.data.local.UserProfileDao
import com.example.data.local.WorkoutLogDao
import com.example.data.local.WorkoutPlanDao
import com.example.data.local.WorkoutPlanEntity
import com.example.data.local.WorkoutPlanExerciseEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetLogEntity
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.BodyWeightEntry
import com.example.data.model.EquipmentVariation
import com.example.data.model.Exercise
import com.example.data.model.ExerciseProgressStats
import com.example.data.model.LoggedSetEntry
import com.example.data.model.UserProfile
import com.example.data.model.Weekday
import com.example.data.model.WorkoutPlanItem
import com.example.data.model.WorkoutPlanWithItems
import com.example.data.model.WorkoutSessionSummary
import com.example.ui.GymBroAnalytics
import com.example.ui.theme.GymBroThemeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class GymBroRepository(
    private val exerciseDao: ExerciseDao,
    private val workoutPlanDao: WorkoutPlanDao,
    private val userProfileDao: UserProfileDao,
    private val workoutLogDao: WorkoutLogDao,
    private val bodyWeightDao: BodyWeightDao
) {
    private val seedMutex = Mutex()

    val userProfile: Flow<UserProfile> = userProfileDao.observeProfile()
        .map { it?.toDomain() ?: UserProfile() }

    val recentSessions: Flow<List<WorkoutSessionSummary>> = workoutLogDao.observeRecentSessions()
        .map { list -> list.map { it.toDomain() } }

    val allSetLogs: Flow<List<LoggedSetEntry>> = workoutLogDao.observeAllSetLogs()
        .map { list -> list.map { it.toDomain() } }

    val bodyWeightLogs: Flow<List<BodyWeightEntry>> = bodyWeightDao.observeAllLogs()
        .map { list -> list.map { it.toDomain() } }

    fun observeExerciseProgress(exerciseId: String): Flow<ExerciseProgressStats> =
        workoutLogDao.observeSetLogsForExercise(exerciseId).map { entities ->
            val logs = entities.map { it.toDomain() }
            val workingLogs = logs.filter { !it.isWarmup }.ifEmpty { logs }
            val prKg = workingLogs.maxOfOrNull { it.weightKg } ?: 0.0
            val bestVol = workingLogs.maxOfOrNull { it.weightKg * it.reps } ?: 0.0
            val best1Rm = workingLogs.maxOfOrNull {
                GymBroAnalytics.calculateEstimated1Rm(it.weightKg, it.reps)
            } ?: 0.0
            ExerciseProgressStats(
                personalRecordKg = prKg,
                bestSetVolumeKg = bestVol,
                totalLoggedSets = workingLogs.size,
                historyPoints = workingLogs,
                bestEstimated1RmKg = best1Rm
            )
        }

    val allExercises: Flow<List<Exercise>> = exerciseDao.observeAllExercises()
        .map { list -> list.map { it.toDomain() } }

    fun observeExercise(exerciseId: String): Flow<Exercise?> =
        exerciseDao.observeExerciseById(exerciseId).map { it?.toDomain() }

    val allWorkoutPlans: Flow<List<WorkoutPlanWithItems>> = combine(
        workoutPlanDao.observeAllPlans(),
        workoutPlanDao.observeAllPlanExercises(),
        allExercises
    ) { plans, allItems, exercises ->
        val exerciseMap = exercises.associateBy { it.id }
        val itemsByPlan = allItems.groupBy { it.planId }
        plans.map { plan ->
            val mappedItems = itemsByPlan[plan.id].orEmpty()
                .sortedBy { it.sortOrder }
                .mapNotNull { entity ->
                    val exercise = exerciseMap[entity.exerciseId] ?: return@mapNotNull null
                    WorkoutPlanItem(
                        id = entity.id,
                        planId = entity.planId,
                        exercise = exercise,
                        selectedVariation = EquipmentVariation.fromCode(entity.selectedVariation),
                        sets = entity.sets,
                        reps = entity.reps,
                        weightKg = entity.weightKg,
                        restSeconds = entity.restSeconds,
                        sortOrder = entity.sortOrder
                    )
                }
            WorkoutPlanWithItems(
                id = plan.id,
                name = plan.name,
                goal = plan.goal,
                updatedAt = plan.updatedAt,
                items = mappedItems,
                scheduledDays = Weekday.parseCsv(plan.scheduledDays)
            )
        }
    }

    fun observeWorkoutPlan(planId: Long): Flow<WorkoutPlanWithItems?> = combine(
        workoutPlanDao.observePlanById(planId),
        workoutPlanDao.observeExercisesForPlan(planId),
        allExercises
    ) { plan, items, exercises ->
        if (plan == null) return@combine null
        val exerciseMap = exercises.associateBy { it.id }
        val mappedItems = items
            .sortedBy { it.sortOrder }
            .mapNotNull { entity ->
                val exercise = exerciseMap[entity.exerciseId] ?: return@mapNotNull null
                WorkoutPlanItem(
                    id = entity.id,
                    planId = entity.planId,
                    exercise = exercise,
                    selectedVariation = EquipmentVariation.fromCode(entity.selectedVariation),
                    sets = entity.sets,
                    reps = entity.reps,
                    weightKg = entity.weightKg,
                    restSeconds = entity.restSeconds,
                    sortOrder = entity.sortOrder
                )
            }
        WorkoutPlanWithItems(
            id = plan.id,
            name = plan.name,
            goal = plan.goal,
            updatedAt = plan.updatedAt,
            items = mappedItems,
            scheduledDays = Weekday.parseCsv(plan.scheduledDays)
        )
    }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        seedMutex.withLock {
            // Upsert built-in catalog so existing installs get new exercises and updated variations (custom exercises stay untouched)
            exerciseDao.insertAll(ExerciseCatalogSeeder.buildDefaultExercises())
            if (workoutPlanDao.getPlanCount() == 0) {
                val now = System.currentTimeMillis()
                val pushPlanId = workoutPlanDao.insertPlan(
                    WorkoutPlanEntity(
                        name = "Push Day — Kracht",
                        goal = "Borst, Schouders & Triceps • Maandag",
                        updatedAt = now,
                        scheduledDays = Weekday.toCsv(setOf(Weekday.MONDAY, Weekday.THURSDAY))
                    )
                )
                workoutPlanDao.insertPlanExercise(
                    WorkoutPlanExerciseEntity(
                        planId = pushPlanId,
                        exerciseId = "bench_press",
                        selectedVariation = EquipmentVariation.BARBELL.name,
                        sets = 4,
                        reps = 8,
                        weightKg = 65.0,
                        restSeconds = 120,
                        sortOrder = 0
                    )
                )
                workoutPlanDao.insertPlanExercise(
                    WorkoutPlanExerciseEntity(
                        planId = pushPlanId,
                        exerciseId = "overhead_press",
                        selectedVariation = EquipmentVariation.DUMBBELL.name,
                        sets = 3,
                        reps = 10,
                        weightKg = 20.0,
                        restSeconds = 90,
                        sortOrder = 1
                    )
                )
                workoutPlanDao.insertPlanExercise(
                    WorkoutPlanExerciseEntity(
                        planId = pushPlanId,
                        exerciseId = "lateral_raise",
                        selectedVariation = EquipmentVariation.CABLE.name,
                        sets = 4,
                        reps = 14,
                        weightKg = 10.0,
                        restSeconds = 60,
                        sortOrder = 2
                    )
                )
                workoutPlanDao.insertPlanExercise(
                    WorkoutPlanExerciseEntity(
                        planId = pushPlanId,
                        exerciseId = "tricep_pushdown",
                        selectedVariation = EquipmentVariation.CABLE.name,
                        sets = 3,
                        reps = 12,
                        weightKg = 25.0,
                        restSeconds = 60,
                        sortOrder = 3
                    )
                )

                val pullLegsPlanId = workoutPlanDao.insertPlan(
                    WorkoutPlanEntity(
                        name = "Full Body — Onderrug-slim",
                        goal = "Rug, Benen & Core met gebalanceerde belasting",
                        updatedAt = now - 60_000L,
                        scheduledDays = Weekday.toCsv(setOf(Weekday.WEDNESDAY, Weekday.SATURDAY))
                    )
                )
                workoutPlanDao.insertPlanExercise(
                    WorkoutPlanExerciseEntity(
                        planId = pullLegsPlanId,
                        exerciseId = "barbell_squat",
                        selectedVariation = EquipmentVariation.KETTLEBELL.name,
                        sets = 4,
                        reps = 10,
                        weightKg = 24.0,
                        restSeconds = 90,
                        sortOrder = 0
                    )
                )
                workoutPlanDao.insertPlanExercise(
                    WorkoutPlanExerciseEntity(
                        planId = pullLegsPlanId,
                        exerciseId = "pull_up",
                        selectedVariation = EquipmentVariation.CABLE.name,
                        sets = 4,
                        reps = 10,
                        weightKg = 55.0,
                        restSeconds = 90,
                        sortOrder = 1
                    )
                )
                workoutPlanDao.insertPlanExercise(
                    WorkoutPlanExerciseEntity(
                        planId = pullLegsPlanId,
                        exerciseId = "hip_thrust",
                        selectedVariation = EquipmentVariation.BARBELL.name,
                        sets = 4,
                        reps = 10,
                        weightKg = 80.0,
                        restSeconds = 120,
                        sortOrder = 2
                    )
                )
                workoutPlanDao.insertPlanExercise(
                    WorkoutPlanExerciseEntity(
                        planId = pullLegsPlanId,
                        exerciseId = "hanging_leg_raise",
                        selectedVariation = EquipmentVariation.BODYWEIGHT.name,
                        sets = 3,
                        reps = 12,
                        weightKg = 0.0,
                        restSeconds = 60,
                        sortOrder = 3
                    )
                )
            }
        }
    }

    suspend fun createPlan(
        name: String,
        goal: String,
        scheduledDays: Set<Weekday> = emptySet()
    ): Long = withContext(Dispatchers.IO) {
        workoutPlanDao.insertPlan(
            WorkoutPlanEntity(
                name = name.trim(),
                goal = goal.trim(),
                updatedAt = System.currentTimeMillis(),
                scheduledDays = Weekday.toCsv(scheduledDays)
            )
        )
    }

    suspend fun createPlanWithExercises(
        preview: com.example.ai.GeneratedPlanPreview
    ): Long = withContext(Dispatchers.IO) {
        val newPlanId = workoutPlanDao.insertPlan(
            WorkoutPlanEntity(
                name = preview.name.trim(),
                goal = preview.goal.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
        preview.exercises.forEachIndexed { index, suggestion ->
            workoutPlanDao.insertPlanExercise(
                WorkoutPlanExerciseEntity(
                    planId = newPlanId,
                    exerciseId = suggestion.exerciseId,
                    selectedVariation = suggestion.variation.name,
                    sets = suggestion.sets.coerceIn(1, 20),
                    reps = suggestion.reps.coerceIn(1, 100),
                    weightKg = suggestion.weightKg.coerceIn(0.0, 500.0),
                    restSeconds = suggestion.restSeconds.coerceIn(15, 600),
                    sortOrder = index
                )
            )
        }
        newPlanId
    }

    suspend fun updatePlan(
        planId: Long,
        name: String,
        goal: String,
        scheduledDays: Set<Weekday>? = null
    ) = withContext(Dispatchers.IO) {
        val existingDays = scheduledDays?.let { Weekday.toCsv(it) }
            ?: workoutPlanDao.getPlanByIdOnce(planId)?.scheduledDays.orEmpty()
        workoutPlanDao.updatePlan(
            WorkoutPlanEntity(
                id = planId,
                name = name.trim(),
                goal = goal.trim(),
                updatedAt = System.currentTimeMillis(),
                scheduledDays = existingDays
            )
        )
    }

    suspend fun togglePlanWeekday(planId: Long, day: Weekday): Set<Weekday> = withContext(Dispatchers.IO) {
        val existing = workoutPlanDao.getPlanByIdOnce(planId) ?: return@withContext emptySet()
        val currentDays = Weekday.parseCsv(existing.scheduledDays)
        val updatedDays = if (day in currentDays) currentDays - day else currentDays + day
        workoutPlanDao.updatePlanScheduledDays(
            planId = planId,
            scheduledDays = Weekday.toCsv(updatedDays),
            timestamp = System.currentTimeMillis()
        )
        updatedDays
    }

    suspend fun deletePlan(planId: Long) = withContext(Dispatchers.IO) {
        workoutPlanDao.deletePlanById(planId)
    }

    suspend fun addExerciseToPlan(
        planId: Long,
        exerciseId: String,
        variation: EquipmentVariation,
        sets: Int,
        reps: Int,
        weightKg: Double,
        restSeconds: Int
    ) = withContext(Dispatchers.IO) {
        val nextOrder = workoutPlanDao.getMaxSortOrder(planId) + 1
        workoutPlanDao.insertPlanExercise(
            WorkoutPlanExerciseEntity(
                planId = planId,
                exerciseId = exerciseId,
                selectedVariation = variation.name,
                sets = sets.coerceIn(1, 20),
                reps = reps.coerceIn(1, 100),
                weightKg = weightKg.coerceIn(0.0, 500.0),
                restSeconds = restSeconds.coerceIn(15, 600),
                sortOrder = nextOrder
            )
        )
        workoutPlanDao.touchPlan(planId)
    }

    suspend fun updatePlanExercise(
        item: WorkoutPlanItem,
        variation: EquipmentVariation,
        sets: Int,
        reps: Int,
        weightKg: Double,
        restSeconds: Int
    ) = withContext(Dispatchers.IO) {
        workoutPlanDao.updatePlanExercise(
            WorkoutPlanExerciseEntity(
                id = item.id,
                planId = item.planId,
                exerciseId = item.exercise.id,
                selectedVariation = variation.name,
                sets = sets.coerceIn(1, 20),
                reps = reps.coerceIn(1, 100),
                weightKg = weightKg.coerceIn(0.0, 500.0),
                restSeconds = restSeconds.coerceIn(15, 600),
                sortOrder = item.sortOrder
            )
        )
        workoutPlanDao.touchPlan(item.planId)
    }

    suspend fun removePlanExercise(planId: Long, itemId: Long) = withContext(Dispatchers.IO) {
        workoutPlanDao.deletePlanExerciseById(itemId)
        workoutPlanDao.touchPlan(planId)
    }

    suspend fun movePlanExercise(items: List<WorkoutPlanItem>, fromIndex: Int, toIndex: Int) =
        withContext(Dispatchers.IO) {
            if (fromIndex !in items.indices || toIndex !in items.indices || fromIndex == toIndex) {
                return@withContext
            }
            val mutable = items.toMutableList()
            val moved = mutable.removeAt(fromIndex)
            mutable.add(toIndex, moved)
            val updatedEntities = mutable.mapIndexed { index, item ->
                WorkoutPlanExerciseEntity(
                    id = item.id,
                    planId = item.planId,
                    exerciseId = item.exercise.id,
                    selectedVariation = item.selectedVariation.name,
                    sets = item.sets,
                    reps = item.reps,
                    weightKg = item.weightKg,
                    restSeconds = item.restSeconds,
                    sortOrder = index
                )
            }
            workoutPlanDao.updatePlanExercises(updatedEntities)
            items.firstOrNull()?.let { workoutPlanDao.touchPlan(it.planId) }
        }

    suspend fun saveUserProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        userProfileDao.upsertProfile(profile.toEntity())
    }

    suspend fun duplicatePlan(plan: WorkoutPlanWithItems): Long = withContext(Dispatchers.IO) {
        val copyName = "${plan.name} (Kopie)"
        val newPlanId = workoutPlanDao.insertPlan(
            WorkoutPlanEntity(
                name = copyName,
                goal = plan.goal,
                updatedAt = System.currentTimeMillis(),
                scheduledDays = Weekday.toCsv(plan.scheduledDays)
            )
        )
        plan.items.sortedBy { it.sortOrder }.forEachIndexed { index, item ->
            workoutPlanDao.insertPlanExercise(
                WorkoutPlanExerciseEntity(
                    planId = newPlanId,
                    exerciseId = item.exercise.id,
                    selectedVariation = item.selectedVariation.name,
                    sets = item.sets,
                    reps = item.reps,
                    weightKg = item.weightKg,
                    restSeconds = item.restSeconds,
                    sortOrder = index
                )
            )
        }
        newPlanId
    }

    suspend fun swapPlanExercise(
        item: WorkoutPlanItem,
        replacement: Exercise
    ) = withContext(Dispatchers.IO) {
        val chosenVariation = replacement.variations
            .firstOrNull { it.equipment == item.selectedVariation }?.equipment
            ?: replacement.variations.firstOrNull()?.equipment
            ?: EquipmentVariation.DUMBBELL
        workoutPlanDao.updatePlanExercise(
            WorkoutPlanExerciseEntity(
                id = item.id,
                planId = item.planId,
                exerciseId = replacement.id,
                selectedVariation = chosenVariation.name,
                sets = item.sets,
                reps = item.reps,
                weightKg = item.weightKg,
                restSeconds = item.restSeconds,
                sortOrder = item.sortOrder
            )
        )
        workoutPlanDao.touchPlan(item.planId)
    }

    suspend fun addCustomExercise(exercise: Exercise) = withContext(Dispatchers.IO) {
        exerciseDao.insertExercise(exercise.copy(isCustom = true).toEntity())
    }

    suspend fun deleteCustomExercise(exerciseId: String) = withContext(Dispatchers.IO) {
        exerciseDao.deleteCustomExercise(exerciseId)
    }

    suspend fun saveWorkoutSession(
        planId: Long,
        planName: String,
        startedAt: Long,
        completedSets: List<LoggedSetEntry>
    ): Long = withContext(Dispatchers.IO) {
        val completedAt = System.currentTimeMillis()
        val workingSets = completedSets.filter { !it.isWarmup }
        val totalVolume = workingSets.sumOf { set ->
            val effectiveKg = if (set.weightKg > 0.0) set.weightKg else 0.0
            effectiveKg * set.reps
        }
        val sessionId = workoutLogDao.insertSession(
            WorkoutSessionEntity(
                planId = planId,
                planName = planName,
                startedAt = startedAt,
                completedAt = completedAt,
                totalVolumeKg = totalVolume,
                totalCompletedSets = workingSets.size.coerceAtLeast(completedSets.size)
            )
        )
        val entities = completedSets.map { entry ->
            WorkoutSetLogEntity(
                sessionId = sessionId,
                exerciseId = entry.exerciseId,
                exerciseName = entry.exerciseName,
                variation = entry.variation.name,
                setNumber = entry.setNumber,
                reps = entry.reps,
                weightKg = entry.weightKg,
                completedAt = entry.completedAt,
                isWarmup = entry.isWarmup,
                rpe = entry.rpe
            )
        }
        workoutLogDao.insertSetLogs(entities)
        sessionId
    }

    suspend fun deleteWorkoutSession(sessionId: Long) = withContext(Dispatchers.IO) {
        workoutLogDao.deleteSessionById(sessionId)
    }

    suspend fun addBodyWeightEntry(weightKg: Double, note: String = "") = withContext(Dispatchers.IO) {
        val clamped = weightKg.coerceIn(30.0, 250.0)
        bodyWeightDao.insertLog(
            BodyWeightLogEntity(
                weightKg = clamped,
                note = note.trim(),
                recordedAt = System.currentTimeMillis()
            )
        )
        // Keep current profile weight synced with latest weigh-in
        val existingProfile = userProfileDao.getProfileOnce()
        if (existingProfile != null) {
            userProfileDao.upsertProfile(
                existingProfile.copy(
                    weightKg = clamped,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteBodyWeightEntry(id: Long) = withContext(Dispatchers.IO) {
        bodyWeightDao.deleteLogById(id)
    }

    suspend fun exportBackupJson(themeState: GymBroThemeState): String = withContext(Dispatchers.IO) {
        val snapshot = GymBroBackupSnapshot(
            schemaVersion = 1,
            exportedAt = System.currentTimeMillis(),
            userProfile = userProfileDao.getProfileOnce(),
            customExercises = exerciseDao.getCustomExercisesOnce(),
            plans = GymBroBackupSerializer.buildPlanDtos(
                plans = workoutPlanDao.getAllPlansOnce(),
                allItems = workoutPlanDao.getAllPlanExercisesOnce()
            ),
            sessions = GymBroBackupSerializer.buildSessionDtos(
                sessions = workoutLogDao.getAllSessionsOnce(),
                allLogs = workoutLogDao.getAllSetLogsOnce()
            ),
            bodyWeightLogs = GymBroBackupSerializer.buildBodyWeightDtos(
                bodyWeightDao.getAllLogsOnce()
            ),
            theme = GymBroBackupSerializer.buildThemeDto(themeState)
        )
        GymBroBackupSerializer.toJson(snapshot)
    }

    suspend fun restoreBackupJson(rawJson: String): GymBroThemeState? = withContext(Dispatchers.IO) {
        val snapshot = GymBroBackupSerializer.fromJson(rawJson)

        // Ensure full built-in catalog is up to date while replacing user custom exercises cleanly
        exerciseDao.insertAll(ExerciseCatalogSeeder.buildDefaultExercises())
        exerciseDao.deleteAllCustomExercises()
        if (snapshot.customExercises.isNotEmpty()) {
            exerciseDao.insertAll(snapshot.customExercises.map { it.copy(isCustom = true) })
        }

        snapshot.userProfile?.let { profile ->
            userProfileDao.upsertProfile(profile.copy(id = 1))
        }

        workoutPlanDao.deleteAllPlans()
        snapshot.plans.forEach { planDto ->
            val newPlanId = workoutPlanDao.insertPlan(
                WorkoutPlanEntity(
                    name = planDto.name,
                    goal = planDto.goal,
                    updatedAt = planDto.updatedAt,
                    scheduledDays = Weekday.toCsv(
                        planDto.scheduledDays.mapNotNull { Weekday.fromCode(it) }.toSet()
                    )
                )
            )
            planDto.items.forEachIndexed { idx, itemDto ->
                workoutPlanDao.insertPlanExercise(
                    WorkoutPlanExerciseEntity(
                        planId = newPlanId,
                        exerciseId = itemDto.exerciseId,
                        selectedVariation = itemDto.selectedVariation,
                        sets = itemDto.sets.coerceIn(1, 20),
                        reps = itemDto.reps.coerceIn(1, 100),
                        weightKg = itemDto.weightKg.coerceIn(0.0, 500.0),
                        restSeconds = itemDto.restSeconds.coerceIn(15, 600),
                        sortOrder = idx
                    )
                )
            }
        }

        workoutLogDao.deleteAllSessions()
        snapshot.sessions.forEach { sessionDto ->
            val newSessionId = workoutLogDao.insertSession(
                WorkoutSessionEntity(
                    planId = sessionDto.planId,
                    planName = sessionDto.planName,
                    startedAt = sessionDto.startedAt,
                    completedAt = sessionDto.completedAt,
                    totalVolumeKg = sessionDto.totalVolumeKg,
                    totalCompletedSets = sessionDto.totalCompletedSets
                )
            )
            val setEntities = sessionDto.setLogs.map { logDto ->
                WorkoutSetLogEntity(
                    sessionId = newSessionId,
                    exerciseId = logDto.exerciseId,
                    exerciseName = logDto.exerciseName,
                    variation = logDto.variation,
                    setNumber = logDto.setNumber,
                    reps = logDto.reps,
                    weightKg = logDto.weightKg,
                    completedAt = logDto.completedAt,
                    isWarmup = logDto.isWarmup,
                    rpe = logDto.rpe
                )
            }
            if (setEntities.isNotEmpty()) {
                workoutLogDao.insertSetLogs(setEntities)
            }
        }

        bodyWeightDao.deleteAllLogs()
        snapshot.bodyWeightLogs.forEach { bw ->
            bodyWeightDao.insertLog(
                BodyWeightLogEntity(
                    weightKg = bw.weightKg.coerceIn(30.0, 250.0),
                    note = bw.note,
                    recordedAt = bw.recordedAt
                )
            )
        }

        snapshot.theme?.let { GymBroBackupSerializer.restoreThemeState(it) }
    }
}
