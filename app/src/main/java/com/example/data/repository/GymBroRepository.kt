package com.example.data.repository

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
import com.example.data.model.EquipmentVariation
import com.example.data.model.Exercise
import com.example.data.model.ExerciseProgressStats
import com.example.data.model.LoggedSetEntry
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutPlanItem
import com.example.data.model.WorkoutPlanWithItems
import com.example.data.model.WorkoutSessionSummary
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
    private val workoutLogDao: WorkoutLogDao
) {
    private val seedMutex = Mutex()

    val userProfile: Flow<UserProfile> = userProfileDao.observeProfile()
        .map { it?.toDomain() ?: UserProfile() }

    val recentSessions: Flow<List<WorkoutSessionSummary>> = workoutLogDao.observeRecentSessions()
        .map { list -> list.map { it.toDomain() } }

    fun observeExerciseProgress(exerciseId: String): Flow<ExerciseProgressStats> =
        workoutLogDao.observeSetLogsForExercise(exerciseId).map { entities ->
            val logs = entities.map { it.toDomain() }
            val prKg = logs.maxOfOrNull { it.weightKg } ?: 0.0
            val bestVol = logs.maxOfOrNull { it.weightKg * it.reps } ?: 0.0
            ExerciseProgressStats(
                personalRecordKg = prKg,
                bestSetVolumeKg = bestVol,
                totalLoggedSets = logs.size,
                historyPoints = logs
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
                items = mappedItems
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
            items = mappedItems
        )
    }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        seedMutex.withLock {
            if (exerciseDao.getExerciseCount() == 0) {
                exerciseDao.insertAll(ExerciseCatalogSeeder.buildDefaultExercises())
            }
            if (workoutPlanDao.getPlanCount() == 0) {
                val now = System.currentTimeMillis()
                val pushPlanId = workoutPlanDao.insertPlan(
                    WorkoutPlanEntity(
                        name = "Push Day — Kracht",
                        goal = "Borst, Schouders & Triceps • Maandag",
                        updatedAt = now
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
                        updatedAt = now - 60_000L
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

    suspend fun createPlan(name: String, goal: String): Long = withContext(Dispatchers.IO) {
        workoutPlanDao.insertPlan(
            WorkoutPlanEntity(
                name = name.trim(),
                goal = goal.trim(),
                updatedAt = System.currentTimeMillis()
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

    suspend fun updatePlan(planId: Long, name: String, goal: String) = withContext(Dispatchers.IO) {
        workoutPlanDao.updatePlan(
            WorkoutPlanEntity(
                id = planId,
                name = name.trim(),
                goal = goal.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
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
                updatedAt = System.currentTimeMillis()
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
        val totalVolume = completedSets.sumOf { set ->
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
                totalCompletedSets = completedSets.size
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
                completedAt = entry.completedAt
            )
        }
        workoutLogDao.insertSetLogs(entities)
        sessionId
    }

    suspend fun deleteWorkoutSession(sessionId: Long) = withContext(Dispatchers.IO) {
        workoutLogDao.deleteSessionById(sessionId)
    }
}
