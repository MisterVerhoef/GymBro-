package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises ORDER BY primaryMuscle ASC, name ASC")
    fun observeAllExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE id = :exerciseId LIMIT 1")
    fun observeExerciseById(exerciseId: String): Flow<ExerciseEntity?>

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun getExerciseCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(exercises: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissing(exercises: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: ExerciseEntity)

    @Query("DELETE FROM exercises WHERE id = :exerciseId AND isCustom = 1")
    suspend fun deleteCustomExercise(exerciseId: String)

    @Query("SELECT * FROM exercises WHERE isCustom = 1")
    suspend fun getCustomExercisesOnce(): List<ExerciseEntity>

    @Query("DELETE FROM exercises WHERE isCustom = 1")
    suspend fun deleteAllCustomExercises()
}

@Dao
interface WorkoutPlanDao {
    @Query("SELECT * FROM workout_plans ORDER BY updatedAt DESC")
    fun observeAllPlans(): Flow<List<WorkoutPlanEntity>>

    @Query("SELECT * FROM workout_plans ORDER BY updatedAt DESC")
    suspend fun getAllPlansOnce(): List<WorkoutPlanEntity>

    @Query("SELECT * FROM workout_plans WHERE id = :planId LIMIT 1")
    fun observePlanById(planId: Long): Flow<WorkoutPlanEntity?>

    @Query("SELECT * FROM workout_plan_exercises ORDER BY sortOrder ASC, id ASC")
    fun observeAllPlanExercises(): Flow<List<WorkoutPlanExerciseEntity>>

    @Query("SELECT * FROM workout_plan_exercises ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllPlanExercisesOnce(): List<WorkoutPlanExerciseEntity>

    @Query("SELECT * FROM workout_plan_exercises WHERE planId = :planId ORDER BY sortOrder ASC, id ASC")
    fun observeExercisesForPlan(planId: Long): Flow<List<WorkoutPlanExerciseEntity>>

    @Query("SELECT COUNT(*) FROM workout_plans")
    suspend fun getPlanCount(): Int

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM workout_plan_exercises WHERE planId = :planId")
    suspend fun getMaxSortOrder(planId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: WorkoutPlanEntity): Long

    @Query("SELECT * FROM workout_plans WHERE id = :planId LIMIT 1")
    suspend fun getPlanByIdOnce(planId: Long): WorkoutPlanEntity?

    @Update
    suspend fun updatePlan(plan: WorkoutPlanEntity)

    @Query("UPDATE workout_plans SET scheduledDays = :scheduledDays, updatedAt = :timestamp WHERE id = :planId")
    suspend fun updatePlanScheduledDays(planId: Long, scheduledDays: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE workout_plans SET updatedAt = :timestamp WHERE id = :planId")
    suspend fun touchPlan(planId: Long, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM workout_plans WHERE id = :planId")
    suspend fun deletePlanById(planId: Long)

    @Query("DELETE FROM workout_plans")
    suspend fun deleteAllPlans()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlanExercise(item: WorkoutPlanExerciseEntity): Long

    @Update
    suspend fun updatePlanExercise(item: WorkoutPlanExerciseEntity)

    @Update
    suspend fun updatePlanExercises(items: List<WorkoutPlanExerciseEntity>)

    @Query("DELETE FROM workout_plan_exercises WHERE id = :itemId")
    suspend fun deletePlanExerciseById(itemId: Long)
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)
}

@Dao
interface WorkoutLogDao {
    @Query("SELECT * FROM workout_sessions ORDER BY completedAt DESC LIMIT 180")
    fun observeRecentSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions ORDER BY completedAt DESC")
    suspend fun getAllSessionsOnce(): List<WorkoutSessionEntity>

    @Query("SELECT * FROM workout_set_logs WHERE exerciseId = :exerciseId ORDER BY completedAt ASC")
    fun observeSetLogsForExercise(exerciseId: String): Flow<List<WorkoutSetLogEntity>>

    @Query("SELECT * FROM workout_set_logs ORDER BY completedAt DESC")
    fun observeAllSetLogs(): Flow<List<WorkoutSetLogEntity>>

    @Query("SELECT * FROM workout_set_logs ORDER BY completedAt ASC")
    suspend fun getAllSetLogsOnce(): List<WorkoutSetLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetLogs(logs: List<WorkoutSetLogEntity>)

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSessionById(sessionId: Long)

    @Query("DELETE FROM workout_sessions")
    suspend fun deleteAllSessions()
}

@Dao
interface BodyWeightDao {
    @Query("SELECT * FROM body_weight_logs ORDER BY recordedAt DESC LIMIT 120")
    fun observeAllLogs(): Flow<List<BodyWeightLogEntity>>

    @Query("SELECT * FROM body_weight_logs ORDER BY recordedAt ASC")
    suspend fun getAllLogsOnce(): List<BodyWeightLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: BodyWeightLogEntity): Long

    @Query("DELETE FROM body_weight_logs WHERE id = :id")
    suspend fun deleteLogById(id: Long)

    @Query("DELETE FROM body_weight_logs")
    suspend fun deleteAllLogs()
}
