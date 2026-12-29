package com.example.ui

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.timer.RestTimerController
import com.example.timer.RestTimerForegroundService
import com.example.ai.AiCoachMessage
import com.example.ai.AiCoachUiState
import com.example.ai.AiPlanRequest
import com.example.ai.GeneratedPlanPreview
import com.example.ai.GymBroAiService
import com.example.data.local.ThemePreferences
import com.example.data.model.BodyWeightEntry
import com.example.data.model.CompletedWorkoutReport
import com.example.data.model.EquipmentVariation
import com.example.data.model.Exercise
import com.example.data.model.ExerciseProgressStats
import com.example.data.model.LoggedSetEntry
import com.example.data.model.MuscleGroup
import com.example.data.model.UserProfile
import com.example.data.model.Weekday
import com.example.data.model.WorkoutPlanItem
import com.example.data.model.WorkoutPlanWithItems
import com.example.data.model.WorkoutSessionSummary
import com.example.data.repository.GymBroRepository
import com.example.ui.theme.CustomThemeColors
import com.example.ui.theme.GymBroThemePreset
import com.example.ui.theme.GymBroThemeState
import com.example.ui.theme.currentGymBroPalette
import com.example.update.ApkInstallState
import com.example.update.AppUpdateRepository
import com.example.update.InAppApkUpdater
import com.example.update.UpdateStatus
import com.example.update.UpdateUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class RestTimerState(
    val isVisible: Boolean = false,
    val exerciseName: String = "",
    val totalSeconds: Int = 90,
    val remainingSeconds: Int = 90,
    val isRunning: Boolean = false,
    val alertEnabled: Boolean = true,
    val completionCount: Int = 0,
    val endElapsedRealtimeMs: Long? = null,
    val endWallClockMs: Long? = null
) {
    val progress: Float
        get() = if (totalSeconds <= 0) 0f else (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    val isFinished: Boolean
        get() = isVisible && remainingSeconds == 0 && !isRunning
}

data class ActiveSetEntry(
    val planItemId: Long,
    val exerciseId: String,
    val exerciseName: String,
    val variation: EquipmentVariation,
    val setNumber: Int,
    val reps: Int,
    val weightKg: Double,
    val restSeconds: Int,
    val isCompleted: Boolean = false,
    val isWarmup: Boolean = false,
    val rpe: Int? = null
)

data class ActiveWorkoutState(
    val planId: Long,
    val planName: String,
    val startedAt: Long,
    val startedElapsedRealtimeMs: Long = 0L,
    val elapsedSeconds: Int = 0,
    val sets: List<ActiveSetEntry> = emptyList()
) {
    val completedCount: Int get() = sets.count { it.isCompleted }
    val totalCount: Int get() = sets.size
    val totalCompletedVolumeKg: Double
        get() = sets.filter { it.isCompleted && !it.isWarmup }.sumOf { it.weightKg * it.reps }
    val progress: Float
        get() = if (totalCount == 0) 0f else (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)

    /**
     * Computes exact elapsed session seconds including all foreground and background rest pauses
     * using the monotonic elapsedRealtime clock (falling back to wall-clock if unset).
     */
    fun computeElapsedSeconds(
        nowElapsedRealtimeMs: Long,
        nowWallClockMs: Long = System.currentTimeMillis()
    ): Int {
        val elapsedMs = if (startedElapsedRealtimeMs > 0L) {
            (nowElapsedRealtimeMs - startedElapsedRealtimeMs).coerceAtLeast(0L)
        } else {
            (nowWallClockMs - startedAt).coerceAtLeast(0L)
        }
        return (elapsedMs / 1000L).toInt().coerceAtLeast(elapsedSeconds)
    }
}

class GymBroViewModel(
    private val appContext: Context,
    private val repository: GymBroRepository,
    private val themePreferences: ThemePreferences,
    private val updateRepository: AppUpdateRepository,
    private val aiService: GymBroAiService
) : ViewModel() {

    private val _themeState = MutableStateFlow(themePreferences.loadThemeState())
    val themeState: StateFlow<GymBroThemeState> = _themeState.asStateFlow()

    private val apkUpdater = InAppApkUpdater(appContext)

    private val _updateState = MutableStateFlow(updateRepository.loadInitialState())
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    private val _apkInstallState = MutableStateFlow<ApkInstallState>(ApkInstallState.Idle)
    val apkInstallState: StateFlow<ApkInstallState> = _apkInstallState.asStateFlow()

    private val _aiCoachState = MutableStateFlow(AiCoachUiState())
    val aiCoachState: StateFlow<AiCoachUiState> = _aiCoachState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedMuscle = MutableStateFlow<MuscleGroup?>(null)
    val selectedMuscle: StateFlow<MuscleGroup?> = _selectedMuscle.asStateFlow()

    private val _selectedEquipment = MutableStateFlow<EquipmentVariation?>(null)
    val selectedEquipment: StateFlow<EquipmentVariation?> = _selectedEquipment.asStateFlow()

    private val _lowerBackFriendlyOnly = MutableStateFlow(false)
    val lowerBackFriendlyOnly: StateFlow<Boolean> = _lowerBackFriendlyOnly.asStateFlow()

    val restTimer: StateFlow<RestTimerState> = RestTimerController.state

    private val _activeWorkout = MutableStateFlow<ActiveWorkoutState?>(null)
    val activeWorkout: StateFlow<ActiveWorkoutState?> = _activeWorkout.asStateFlow()

    private val _completedWorkoutReport = MutableStateFlow<CompletedWorkoutReport?>(null)
    val completedWorkoutReport: StateFlow<CompletedWorkoutReport?> = _completedWorkoutReport.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var timerJob: Job? = null
    private var workoutElapsedJob: Job? = null
    private var aiJob: Job? = null
    private var updateCheckJob: Job? = null
    private var apkDownloadJob: Job? = null
    private var waitingForInstallPermission: Boolean = false

    val allExercises: StateFlow<List<Exercise>> = repository.allExercises
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredExercises: StateFlow<List<Exercise>> = combine(
        repository.allExercises,
        _searchQuery,
        _selectedMuscle,
        _selectedEquipment,
        _lowerBackFriendlyOnly
    ) { exercises, query, muscle, equipment, lowBackSafe ->
        val normalizedQuery = query.trim().lowercase()
        exercises.filter { exercise ->
            val matchesMuscle = muscle == null ||
                exercise.primaryMuscle == muscle ||
                muscle in exercise.secondaryMuscles
            val matchesEquipment = equipment == null ||
                exercise.variations.any { it.equipment == equipment }
            val matchesSafety = !lowBackSafe || exercise.isLowerBackFriendly
            val matchesQuery = normalizedQuery.isEmpty() ||
                exercise.name.lowercase().contains(normalizedQuery) ||
                exercise.primaryMuscle.displayName.lowercase().contains(normalizedQuery) ||
                exercise.secondaryMuscles.any { it.displayName.lowercase().contains(normalizedQuery) } ||
                exercise.overloadZone.displayName.lowercase().contains(normalizedQuery) ||
                exercise.variations.any {
                    it.equipment.displayName.lowercase().contains(normalizedQuery) ||
                        it.equipment.shortLabel.lowercase().contains(normalizedQuery) ||
                        it.equipment.name.lowercase().contains(normalizedQuery) ||
                        it.note.lowercase().contains(normalizedQuery)
                }
            matchesMuscle && matchesEquipment && matchesSafety && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workoutPlans: StateFlow<List<WorkoutPlanWithItems>> = repository.allWorkoutPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    val recentSessions: StateFlow<List<WorkoutSessionSummary>> = repository.recentSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSetLogs: StateFlow<List<LoggedSetEntry>> = repository.allSetLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bodyWeightLogs: StateFlow<List<BodyWeightEntry>> = repository.bodyWeightLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val overloadSuggestions: StateFlow<Map<String, OverloadSuggestion>> = allSetLogs
        .map { logs ->
            logs.groupBy { it.exerciseId }.mapNotNull { (exerciseId, exLogs) ->
                GymBroAnalytics.computeOverloadSuggestion(exLogs)?.let { exerciseId to it }
            }.toMap()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val workoutConsistency: StateFlow<WorkoutConsistencySummary> = recentSessions
        .map { sessions -> GymBroAnalytics.computeWorkoutConsistency(sessions) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            GymBroAnalytics.computeWorkoutConsistency(emptyList())
        )

    val weeklyMuscleVolumes: StateFlow<List<MuscleVolumeSummary>> = combine(
        workoutPlans,
        userProfile
    ) { plans, profile ->
        GymBroAnalytics.calculateWeeklyMuscleVolume(plans, profile)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyOverview: StateFlow<WeeklyWorkoutOverview> = combine(
        workoutPlans,
        recentSessions
    ) { plans, sessions ->
        GymBroAnalytics.computeWeeklyOverview(plans, sessions)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        GymBroAnalytics.computeWeeklyOverview(emptyList(), emptyList())
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        // Automatically check GitHub Releases silently on launch when a repository is configured
        if (_updateState.value.repoSlug.isNotBlank()) {
            checkForUpdates(silent = true)
        }
    }

    fun observePlan(planId: Long): Flow<WorkoutPlanWithItems?> =
        repository.observeWorkoutPlan(planId)

    fun observeExercise(exerciseId: String): Flow<Exercise?> =
        repository.observeExercise(exerciseId)

    fun observeExerciseProgress(exerciseId: String): Flow<ExerciseProgressStats> =
        repository.observeExerciseProgress(exerciseId)

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectMuscleFilter(muscle: MuscleGroup?) {
        _selectedMuscle.value = if (_selectedMuscle.value == muscle) null else muscle
    }

    fun selectEquipmentFilter(equipment: EquipmentVariation?) {
        _selectedEquipment.value = if (_selectedEquipment.value == equipment) null else equipment
    }

    fun applyMuscleFilterExact(muscle: MuscleGroup) {
        _selectedMuscle.value = muscle
        _selectedEquipment.value = null
        _searchQuery.value = ""
    }

    fun toggleLowerBackFriendly() {
        _lowerBackFriendlyOnly.update { !it }
    }

    fun resetCatalogFilters() {
        _searchQuery.value = ""
        _selectedMuscle.value = null
        _selectedEquipment.value = null
        _lowerBackFriendlyOnly.value = false
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun selectTheme(preset: GymBroThemePreset) {
        val current = _themeState.value
        if (current.preset == preset) return
        themePreferences.saveThemePreset(preset)
        val updated = current.copy(preset = preset)
        currentGymBroPalette = updated.activePalette
        _themeState.value = updated
        _snackbarMessage.value = "Thema gewijzigd naar ${preset.displayName}"
    }

    fun saveCustomTheme(colors: CustomThemeColors) {
        themePreferences.saveCustomTheme(colors, activate = true)
        val updated = GymBroThemeState(
            preset = GymBroThemePreset.CUSTOM,
            customColors = colors
        )
        currentGymBroPalette = updated.activePalette
        _themeState.value = updated
        _snackbarMessage.value = "Eigen kleurenpalet toegepast!"
    }

    // ==================== PLAN CRUD & DUPLICATION ====================

    fun createPlan(
        name: String,
        goal: String,
        scheduledDays: Set<Weekday> = emptySet(),
        onCreated: (Long) -> Unit = {}
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            val id = repository.createPlan(cleanName, goal.trim(), scheduledDays)
            _snackbarMessage.value = "Schema \"$cleanName\" aangemaakt"
            onCreated(id)
        }
    }

    fun updatePlan(
        planId: Long,
        name: String,
        goal: String,
        scheduledDays: Set<Weekday>? = null
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            repository.updatePlan(planId, cleanName, goal.trim(), scheduledDays)
            _snackbarMessage.value = "Schema bijgewerkt"
        }
    }

    fun togglePlanWeekday(planId: Long, day: Weekday) {
        viewModelScope.launch {
            val updated = repository.togglePlanWeekday(planId, day)
            _snackbarMessage.value = if (day in updated) {
                "Schema ingepland op ${day.fullName}"
            } else {
                "Schema losgekoppeld van ${day.fullName}"
            }
        }
    }

    fun duplicatePlan(plan: WorkoutPlanWithItems) {
        viewModelScope.launch {
            repository.duplicatePlan(plan)
            _snackbarMessage.value = "\"${plan.name}\" gedupliceerd"
        }
    }

    fun deletePlan(planId: Long) {
        viewModelScope.launch {
            if (_activeWorkout.value?.planId == planId) {
                cancelActiveWorkout()
            }
            repository.deletePlan(planId)
            _snackbarMessage.value = "Schema verwijderd"
        }
    }

    fun addExerciseToPlan(
        planId: Long,
        exercise: Exercise,
        variation: EquipmentVariation,
        sets: Int,
        reps: Int,
        weightKg: Double,
        restSeconds: Int
    ) {
        viewModelScope.launch {
            repository.addExerciseToPlan(
                planId = planId,
                exerciseId = exercise.id,
                variation = variation,
                sets = sets,
                reps = reps,
                weightKg = weightKg,
                restSeconds = restSeconds
            )
            _snackbarMessage.value = "${exercise.name} (${variation.shortLabel}) toegevoegd"
        }
    }

    fun createPlanAndAddExercise(
        planName: String,
        planGoal: String,
        exercise: Exercise,
        variation: EquipmentVariation,
        sets: Int,
        reps: Int,
        weightKg: Double,
        restSeconds: Int
    ) {
        val cleanName = planName.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            val newId = repository.createPlan(cleanName, planGoal.trim())
            repository.addExerciseToPlan(
                planId = newId,
                exerciseId = exercise.id,
                variation = variation,
                sets = sets,
                reps = reps,
                weightKg = weightKg,
                restSeconds = restSeconds
            )
            _snackbarMessage.value = "${exercise.name} toegevoegd aan \"$cleanName\""
        }
    }

    fun updatePlanExercise(
        item: WorkoutPlanItem,
        variation: EquipmentVariation,
        sets: Int,
        reps: Int,
        weightKg: Double,
        restSeconds: Int
    ) {
        viewModelScope.launch {
            repository.updatePlanExercise(
                item = item,
                variation = variation,
                sets = sets,
                reps = reps,
                weightKg = weightKg,
                restSeconds = restSeconds
            )
            _snackbarMessage.value = "${item.exercise.name} bijgewerkt"
        }
    }

    fun swapPlanExercise(item: WorkoutPlanItem, replacement: Exercise) {
        viewModelScope.launch {
            repository.swapPlanExercise(item, replacement)
            _snackbarMessage.value = "Gewisseld naar ${replacement.name} (veiliger alternatief)"
        }
    }

    fun removePlanExercise(planId: Long, itemId: Long) {
        viewModelScope.launch {
            repository.removePlanExercise(planId, itemId)
        }
    }

    fun movePlanExercise(items: List<WorkoutPlanItem>, fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            repository.movePlanExercise(items, fromIndex, toIndex)
        }
    }

    // ==================== CUSTOM EXERCISES & PROFILE ====================

    fun addCustomExercise(exercise: Exercise) {
        viewModelScope.launch {
            repository.addCustomExercise(exercise)
            _snackbarMessage.value = "Eigen oefening \"${exercise.name}\" toegevoegd"
        }
    }

    fun deleteCustomExercise(exerciseId: String, name: String) {
        viewModelScope.launch {
            repository.deleteCustomExercise(exerciseId)
            _snackbarMessage.value = "\"$name\" verwijderd"
        }
    }

    fun saveUserProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveUserProfile(profile)
            _snackbarMessage.value = "Profiel lokaal opgeslagen!"
        }
    }

    // ==================== ACTIVE WORKOUT MODE & LOGGING ====================

    fun startWorkout(plan: WorkoutPlanWithItems) {
        if (plan.items.isEmpty()) return
        val initialSets = plan.items.flatMap { item ->
            (1..item.sets).map { setNum ->
                ActiveSetEntry(
                    planItemId = item.id,
                    exerciseId = item.exercise.id,
                    exerciseName = item.exercise.name,
                    variation = item.selectedVariation,
                    setNumber = setNum,
                    reps = item.reps,
                    weightKg = item.weightKg,
                    restSeconds = item.restSeconds,
                    isCompleted = false
                )
            }
        }
        _activeWorkout.value = ActiveWorkoutState(
            planId = plan.id,
            planName = plan.name,
            startedAt = System.currentTimeMillis(),
            startedElapsedRealtimeMs = SystemClock.elapsedRealtime(),
            elapsedSeconds = 0,
            sets = initialSets
        )
        launchWorkoutClock()
        _snackbarMessage.value = "Workout gestart — vink je sets af!"
    }

    fun toggleActiveSetCompleted(planItemId: Long, setNumber: Int) {
        val current = _activeWorkout.value ?: return
        var newlyCompletedSet: ActiveSetEntry? = null
        val updatedSets = current.sets.map { entry ->
            if (entry.planItemId == planItemId && entry.setNumber == setNumber) {
                val toggled = entry.copy(isCompleted = !entry.isCompleted)
                if (toggled.isCompleted) newlyCompletedSet = toggled
                toggled
            } else {
                entry
            }
        }
        _activeWorkout.value = current.copy(sets = updatedSets)
        newlyCompletedSet?.let { set ->
            startRestTimer(set.exerciseName, set.restSeconds)
        }
    }

    fun updateActiveSetMetrics(planItemId: Long, setNumber: Int, reps: Int, weightKg: Double) {
        val current = _activeWorkout.value ?: return
        val updatedSets = current.sets.map { entry ->
            if (entry.planItemId == planItemId && entry.setNumber == setNumber) {
                entry.copy(
                    reps = reps.coerceIn(1, 100),
                    weightKg = weightKg.coerceIn(0.0, 500.0)
                )
            } else {
                entry
            }
        }
        _activeWorkout.value = current.copy(sets = updatedSets)
    }

    fun toggleActiveSetWarmup(planItemId: Long, setNumber: Int) {
        val current = _activeWorkout.value ?: return
        val updatedSets = current.sets.map { entry ->
            if (entry.planItemId == planItemId && entry.setNumber == setNumber) {
                entry.copy(isWarmup = !entry.isWarmup)
            } else {
                entry
            }
        }
        _activeWorkout.value = current.copy(sets = updatedSets)
    }

    fun setActiveSetRpe(planItemId: Long, setNumber: Int, rpe: Int?) {
        val current = _activeWorkout.value ?: return
        val clamped = rpe?.coerceIn(6, 10)
        val updatedSets = current.sets.map { entry ->
            if (entry.planItemId == planItemId && entry.setNumber == setNumber) {
                entry.copy(rpe = if (entry.rpe == clamped) null else clamped)
            } else {
                entry
            }
        }
        _activeWorkout.value = current.copy(sets = updatedSets)
    }

    fun addActiveSet(planItemId: Long) {
        val current = _activeWorkout.value ?: return
        val existingForExercise = current.sets.filter { it.planItemId == planItemId }
        val template = existingForExercise.lastOrNull() ?: return
        val nextSetNumber = (existingForExercise.maxOfOrNull { it.setNumber } ?: 0) + 1
        val newSet = template.copy(
            setNumber = nextSetNumber,
            isCompleted = false,
            isWarmup = false,
            rpe = null
        )
        val lastIdx = current.sets.indexOfLast { it.planItemId == planItemId }
        val updated = current.sets.toMutableList().apply {
            add(lastIdx + 1, newSet)
        }
        _activeWorkout.value = current.copy(sets = updated)
    }

    fun removeActiveSet(planItemId: Long, setNumber: Int) {
        val current = _activeWorkout.value ?: return
        val countForItem = current.sets.count { it.planItemId == planItemId }
        if (countForItem <= 1) return
        val filtered = current.sets.filterNot { it.planItemId == planItemId && it.setNumber == setNumber }
        var runningSetNo = 0
        val renumbered = filtered.map { entry ->
            if (entry.planItemId == planItemId) {
                runningSetNo++
                entry.copy(setNumber = runningSetNo)
            } else {
                entry
            }
        }
        _activeWorkout.value = current.copy(sets = renumbered)
    }

    fun applyOverloadSuggestionToActiveExercise(planItemId: Long, suggestedWeightKg: Double, suggestedReps: Int) {
        val current = _activeWorkout.value ?: return
        val updated = current.sets.map { entry ->
            if (entry.planItemId == planItemId && !entry.isCompleted && !entry.isWarmup) {
                entry.copy(
                    weightKg = suggestedWeightKg.coerceIn(0.0, 500.0),
                    reps = suggestedReps.coerceIn(1, 100)
                )
            } else {
                entry
            }
        }
        _activeWorkout.value = current.copy(sets = updated)
        _snackbarMessage.value = "Overload-doel toegepast op openstaande sets"
    }

    fun finishActiveWorkout() {
        val session = _activeWorkout.value ?: return
        val completed = session.sets.filter { it.isCompleted }
        if (completed.isEmpty()) {
            _snackbarMessage.value = "Vink minimaal 1 set af om je workout op te slaan"
            return
        }
        workoutElapsedJob?.cancel()
        val now = System.currentTimeMillis()
        val finalElapsedSeconds = session.computeElapsedSeconds(
            nowElapsedRealtimeMs = SystemClock.elapsedRealtime(),
            nowWallClockMs = now
        )
        val effectiveStartedAt = (now - finalElapsedSeconds * 1000L).coerceAtMost(session.startedAt)
        val entries = completed.map {
            LoggedSetEntry(
                exerciseId = it.exerciseId,
                exerciseName = it.exerciseName,
                variation = it.variation,
                setNumber = it.setNumber,
                reps = it.reps,
                weightKg = it.weightKg,
                completedAt = now,
                isWarmup = it.isWarmup,
                rpe = it.rpe
            )
        }
        val historicalLogs = allSetLogs.value
        val brokenPrs = GymBroAnalytics.detectBrokenPrs(entries, historicalLogs)
        val workingSetsCount = entries.count { !it.isWarmup }
        val warmupSetsCount = entries.count { it.isWarmup }
        val report = CompletedWorkoutReport(
            planName = session.planName,
            durationSeconds = finalElapsedSeconds,
            workingSets = workingSetsCount,
            warmupSets = warmupSetsCount,
            totalVolumeKg = session.totalCompletedVolumeKg,
            brokenPrs = brokenPrs
        )

        viewModelScope.launch {
            repository.saveWorkoutSession(
                planId = session.planId,
                planName = session.planName,
                startedAt = effectiveStartedAt,
                completedSets = entries
            )
            _activeWorkout.value = null
            dismissRestTimer()
            _completedWorkoutReport.value = report
        }
    }

    fun dismissCompletedWorkoutReport() {
        _completedWorkoutReport.value = null
    }

    fun addBodyWeightEntry(weightKg: Double, note: String = "") {
        viewModelScope.launch {
            repository.addBodyWeightEntry(weightKg, note)
            _snackbarMessage.value = "Gewicht (${"%.1f".format(weightKg)} kg) gelogd!"
        }
    }

    fun deleteBodyWeightEntry(id: Long) {
        viewModelScope.launch {
            repository.deleteBodyWeightEntry(id)
        }
    }

    fun exportBackupToUri(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            try {
                val json = repository.exportBackupJson(_themeState.value)
                withContext(Dispatchers.IO) {
                    contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                        stream.flush()
                    } ?: throw IllegalStateException("Kan back-upbestand niet schrijven.")
                }
                _snackbarMessage.value = "JSON back-up succesvol opgeslagen!"
            } catch (e: Exception) {
                Log.e(AI_TAG, "Backup export failed", e)
                _snackbarMessage.value = "Exporteren mislukt: ${e.localizedMessage ?: "onbekende fout"}"
            }
        }
    }

    fun restoreBackupFromUri(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            try {
                val rawJson = withContext(Dispatchers.IO) {
                    contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                        ?: throw IllegalStateException("Kan back-upbestand niet lezen.")
                }
                val restoredTheme = repository.restoreBackupJson(rawJson)
                if (restoredTheme != null) {
                    themePreferences.saveThemePreset(restoredTheme.preset)
                    themePreferences.saveCustomTheme(
                        restoredTheme.customColors,
                        activate = restoredTheme.preset == GymBroThemePreset.CUSTOM
                    )
                    currentGymBroPalette = restoredTheme.activePalette
                    _themeState.value = restoredTheme
                }
                _snackbarMessage.value = "Back-up volledig hersteld!"
            } catch (e: Exception) {
                Log.e(AI_TAG, "Backup restore failed", e)
                _snackbarMessage.value = "Herstellen mislukt: ${e.localizedMessage ?: "ongeldig JSON-bestand"}"
            }
        }
    }

    fun cancelActiveWorkout() {
        workoutElapsedJob?.cancel()
        _activeWorkout.value = null
    }

    fun deleteWorkoutSession(sessionId: Long) {
        viewModelScope.launch {
            repository.deleteWorkoutSession(sessionId)
            _snackbarMessage.value = "Sessie uit logboek verwijderd"
        }
    }

    fun syncWorkoutClockOnResume() {
        val current = _activeWorkout.value ?: return
        val synced = current.computeElapsedSeconds(SystemClock.elapsedRealtime())
        if (synced != current.elapsedSeconds) {
            _activeWorkout.value = current.copy(elapsedSeconds = synced)
        }
        launchWorkoutClock()
    }

    private fun launchWorkoutClock() {
        workoutElapsedJob?.cancel()
        workoutElapsedJob = viewModelScope.launch {
            while (true) {
                val current = _activeWorkout.value ?: break
                val synced = current.computeElapsedSeconds(SystemClock.elapsedRealtime())
                if (synced != current.elapsedSeconds) {
                    _activeWorkout.value = current.copy(elapsedSeconds = synced)
                }
                delay(500L)
            }
        }
    }

    // ==================== BACKGROUND-CAPABLE REST TIMER ====================

    fun startRestTimer(exerciseName: String, seconds: Int) {
        RestTimerController.start(exerciseName, seconds)
        RestTimerForegroundService.syncWithService(appContext)
        launchCountdownLoop()
    }

    fun toggleRestTimerAlerts() {
        RestTimerController.toggleAlerts()
    }

    fun toggleRestTimerRunning() {
        RestTimerController.toggleRunning()
        RestTimerForegroundService.syncWithService(appContext)
        if (RestTimerController.state.value.isRunning) {
            launchCountdownLoop()
        } else {
            timerJob?.cancel()
        }
    }

    fun addRestSeconds(delta: Int) {
        RestTimerController.addSeconds(delta)
        RestTimerForegroundService.syncWithService(appContext)
        if (RestTimerController.state.value.isRunning) {
            launchCountdownLoop()
        }
    }

    fun resetRestTimer() {
        RestTimerController.reset()
        RestTimerForegroundService.syncWithService(appContext)
        launchCountdownLoop()
    }

    fun dismissRestTimer() {
        timerJob?.cancel()
        RestTimerController.dismiss()
        RestTimerForegroundService.syncWithService(appContext)
    }

    fun syncRestTimerOnResume() {
        RestTimerController.syncTick()
        if (RestTimerController.state.value.isRunning) {
            launchCountdownLoop()
        }
    }

    fun syncRestTimerNotificationService() {
        RestTimerForegroundService.syncWithService(appContext)
    }

    private fun launchCountdownLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(350L)
                RestTimerController.syncTick()
                val current = RestTimerController.state.value
                if (!current.isRunning || !current.isVisible) break
            }
        }
    }

    // ==================== IN-APP UPDATES (GITHUB RELEASES) ====================

    fun saveUpdateRepoSlug(rawInput: String): Boolean {
        val normalized = updateRepository.saveRepoSlug(rawInput) ?: return false
        _updateState.update {
            it.copy(
                repoSlug = normalized,
                dismissedBannerTag = "",
                status = UpdateStatus.Idle
            )
        }
        _snackbarMessage.value = "GitHub-repo ingesteld: $normalized"
        checkForUpdates(silent = false)
        return true
    }

    fun checkForUpdates(silent: Boolean = false) {
        val repoSlug = _updateState.value.repoSlug
        if (repoSlug.isBlank()) {
            _updateState.update { it.copy(status = UpdateStatus.NotConfigured) }
            return
        }
        updateCheckJob?.cancel()
        updateCheckJob = viewModelScope.launch {
            _updateState.update { it.copy(status = UpdateStatus.Checking) }
            val result = updateRepository.checkForUpdate(repoSlug)
            val checkedAt = if (result is UpdateStatus.UpToDate || result is UpdateStatus.UpdateAvailable) {
                System.currentTimeMillis()
            } else {
                _updateState.value.lastCheckedAt
            }
            _updateState.update {
                it.copy(
                    status = result,
                    lastCheckedAt = checkedAt
                )
            }
            if (!silent) {
                when (result) {
                    is UpdateStatus.UpToDate -> {
                        _snackbarMessage.value = "GymBro v${_updateState.value.currentVersion} is helemaal up-to-date!"
                    }
                    is UpdateStatus.UpdateAvailable -> {
                        _snackbarMessage.value = "Nieuwe versie v${result.release.cleanVersion} gevonden!"
                    }
                    is UpdateStatus.Error -> {
                        _snackbarMessage.value = result.message
                    }
                    else -> Unit
                }
            }
        }
    }

    fun dismissUpdateBanner() {
        val tag = _updateState.value.availableRelease?.tagName ?: return
        updateRepository.dismissBannerForTag(tag)
        _updateState.update { it.copy(dismissedBannerTag = tag) }
    }

    fun startInAppUpdate(launcherContext: Context) {
        val release = _updateState.value.availableRelease ?: return
        if (release.apkDownloadUrl.isNullOrBlank()) {
            _apkInstallState.value = ApkInstallState.Error(
                "Deze release bevat geen direct .apk-bestand. Open de release op GitHub."
            )
            return
        }
        apkDownloadJob?.cancel()
        waitingForInstallPermission = false
        _apkInstallState.value = ApkInstallState.Downloading(
            downloadedBytes = 0L,
            totalBytes = release.apkSizeBytes,
            progress = if (release.apkSizeBytes > 0L) 0f else null
        )
        apkDownloadJob = viewModelScope.launch {
            val result = apkUpdater.downloadAndVerifyApk(
                release = release,
                onProgress = { downloaded, total, progress ->
                    _apkInstallState.value = ApkInstallState.Downloading(
                        downloadedBytes = downloaded,
                        totalBytes = total,
                        progress = progress
                    )
                },
                onVerifying = {
                    _apkInstallState.value = ApkInstallState.Verifying
                }
            )
            _apkInstallState.value = result
            if (result is ApkInstallState.ReadyToInstall && !result.needsInstallPermission) {
                val launched = apkUpdater.launchSystemInstaller(launcherContext, result.apkFilePath)
                if (!launched) {
                    _snackbarMessage.value = "Kon Android-installatiescherm niet openen."
                }
            }
        }
    }

    fun cancelInAppUpdate() {
        apkDownloadJob?.cancel()
        apkDownloadJob = null
        waitingForInstallPermission = false
        _apkInstallState.value = ApkInstallState.Idle
    }

    fun installDownloadedApk(launcherContext: Context) {
        val state = _apkInstallState.value
        val apkPath = when (state) {
            is ApkInstallState.ReadyToInstall -> state.apkFilePath
            is ApkInstallState.SignatureMismatch -> state.apkFilePath
            else -> return
        }
        if (!apkUpdater.canRequestPackageInstalls()) {
            openInstallPermissionSettings(launcherContext)
            return
        }
        val launched = apkUpdater.launchSystemInstaller(launcherContext, apkPath)
        if (!launched) {
            _snackbarMessage.value = "Kon Android-installatiescherm niet openen."
        }
    }

    fun openInstallPermissionSettings(launcherContext: Context) {
        waitingForInstallPermission = true
        val opened = apkUpdater.openInstallUnknownAppsSettings(launcherContext)
        if (!opened) {
            waitingForInstallPermission = false
            _snackbarMessage.value = "Open Instellingen → Apps → GymBro → Onbekende apps installeren."
        }
    }

    fun refreshInstallPermissionOnResume(launcherContext: Context) {
        val current = _apkInstallState.value
        if (current is ApkInstallState.ReadyToInstall) {
            val canInstall = apkUpdater.canRequestPackageInstalls()
            if (current.needsInstallPermission && canInstall) {
                _apkInstallState.value = current.copy(needsInstallPermission = false)
                if (waitingForInstallPermission) {
                    waitingForInstallPermission = false
                    apkUpdater.launchSystemInstaller(launcherContext, current.apkFilePath)
                }
            }
        }
    }

    fun resetApkInstallState() {
        if (_apkInstallState.value !is ApkInstallState.Downloading &&
            _apkInstallState.value !is ApkInstallState.Verifying
        ) {
            waitingForInstallPermission = false
            _apkInstallState.value = ApkInstallState.Idle
        }
    }

    // ==================== GYMBRO AI COACH (FIREBASE AI LOGIC) ====================

    private fun buildCurrentAthleteContext(): String = aiService.buildAthleteContextBlock(
        profile = userProfile.value,
        plans = workoutPlans.value,
        catalog = allExercises.value,
        weeklyVolumes = weeklyMuscleVolumes.value,
        recentSessions = recentSessions.value
    )

    fun sendAiCoachMessage(prompt: String) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty()) return
        if (_aiCoachState.value.isStreaming || _aiCoachState.value.isGeneratingPlan) return

        val previousHistory = _aiCoachState.value.messages
        val userMsg = AiCoachMessage(isUser = true, text = cleanPrompt)
        val placeholderAiMsg = AiCoachMessage(isUser = false, text = "", isStreaming = true)

        _aiCoachState.update {
            it.copy(
                messages = it.messages + userMsg + placeholderAiMsg,
                isStreaming = true,
                errorMessage = null,
                lastFailedPrompt = null
            )
        }

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            try {
                val contextBlock = buildCurrentAthleteContext()
                val finalReply = aiService.sendChatMessageStream(
                    previousMessages = previousHistory,
                    userMessage = cleanPrompt,
                    athleteContextBlock = contextBlock
                ) { streamedText ->
                    _aiCoachState.update { state ->
                        state.copy(
                            messages = state.messages.map { msg ->
                                if (msg.id == placeholderAiMsg.id) {
                                    msg.copy(text = streamedText, isStreaming = true)
                                } else {
                                    msg
                                }
                            }
                        )
                    }
                }

                if (finalReply.isBlank()) {
                    throw IllegalStateException("GymBro AI Coach gaf een leeg antwoord terug. Probeer het opnieuw.")
                }

                _aiCoachState.update { state ->
                    state.copy(
                        messages = state.messages.map { msg ->
                            if (msg.id == placeholderAiMsg.id) {
                                msg.copy(text = finalReply, isStreaming = false)
                            } else {
                                msg
                            }
                        },
                        isStreaming = false,
                        errorMessage = null
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(AI_TAG, "AI Coach streaming timed out", e)
                failAiMessage(
                    placeholderId = placeholderAiMsg.id,
                    prompt = cleanPrompt,
                    errorText = "Het antwoord duurde te lang (time-out). Controleer je verbinding en probeer het opnieuw."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AI_TAG, "AI Coach streaming failed", e)
                failAiMessage(
                    placeholderId = placeholderAiMsg.id,
                    prompt = cleanPrompt,
                    errorText = formatAiError(e)
                )
            }
        }
    }

    fun generateAiWorkoutPlan(request: AiPlanRequest) {
        if (_aiCoachState.value.isStreaming || _aiCoachState.value.isGeneratingPlan) return

        val catalog = allExercises.value
        val requestSummary = buildString {
            append("Genereer trainingsschema: ${request.splitFocus} • ${request.goal} (~${request.durationMinutes} min)")
            if (request.extraNotes.isNotBlank()) {
                append("\nExtra wens: ${request.extraNotes.trim()}")
            }
        }

        val userMsg = AiCoachMessage(isUser = true, text = requestSummary)
        val placeholderAiMsg = AiCoachMessage(isUser = false, text = "", isStreaming = true)

        _aiCoachState.update {
            it.copy(
                messages = it.messages + userMsg + placeholderAiMsg,
                isGeneratingPlan = true,
                errorMessage = null,
                lastFailedPrompt = null
            )
        }

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            try {
                val contextBlock = buildCurrentAthleteContext()
                val planPreview = aiService.generateStructuredPlan(
                    request = request,
                    athleteContextBlock = contextBlock,
                    catalog = catalog
                )

                val introText = planPreview.rationale.ifBlank {
                    "Hier is een persoonlijk, blessureveilig trainingsschema afgestemd op jouw profiel en catalogus:"
                }

                _aiCoachState.update { state ->
                    state.copy(
                        messages = state.messages.map { msg ->
                            if (msg.id == placeholderAiMsg.id) {
                                msg.copy(
                                    text = introText,
                                    isStreaming = false,
                                    generatedPlan = planPreview
                                )
                            } else {
                                msg
                            }
                        },
                        isGeneratingPlan = false,
                        errorMessage = null
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(AI_TAG, "AI workout plan generation timed out", e)
                failAiMessage(
                    placeholderId = placeholderAiMsg.id,
                    prompt = null,
                    errorText = "Het genereren van het trainingsschema duurde te lang. Probeer het opnieuw."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AI_TAG, "AI workout plan generation failed", e)
                failAiMessage(
                    placeholderId = placeholderAiMsg.id,
                    prompt = null,
                    errorText = formatAiError(e)
                )
            }
        }
    }

    fun saveGeneratedAiPlan(
        messageId: String,
        preview: GeneratedPlanPreview,
        onSaved: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val newPlanId = repository.createPlanWithExercises(preview)
            _aiCoachState.update { state ->
                state.copy(
                    messages = state.messages.map { msg ->
                        if (msg.id == messageId) {
                            msg.copy(savedPlanId = newPlanId)
                        } else {
                            msg
                        }
                    }
                )
            }
            _snackbarMessage.value = "AI-schema \"${preview.name}\" opgeslagen!"
            onSaved(newPlanId)
        }
    }

    fun retryLastAiPrompt() {
        val prompt = _aiCoachState.value.lastFailedPrompt ?: return
        _aiCoachState.update { it.copy(errorMessage = null, lastFailedPrompt = null) }
        sendAiCoachMessage(prompt)
    }

    fun clearAiError() {
        _aiCoachState.update { it.copy(errorMessage = null) }
    }

    fun resetAiCoachChat() {
        aiJob?.cancel()
        _aiCoachState.value = AiCoachUiState()
    }

    private fun failAiMessage(placeholderId: String, prompt: String?, errorText: String) {
        _aiCoachState.update { state ->
            state.copy(
                messages = state.messages.filterNot { it.id == placeholderId && it.text.isBlank() }
                    .map { msg -> if (msg.id == placeholderId) msg.copy(isStreaming = false) else msg },
                isStreaming = false,
                isGeneratingPlan = false,
                errorMessage = errorText,
                lastFailedPrompt = prompt
            )
        }
    }

    private fun formatAiError(e: Exception): String {
        val raw = e.localizedMessage.orEmpty()
        return when {
            raw.contains("Default FirebaseApp is not initialized", ignoreCase = true) ->
                "Firebase is niet geconfigureerd in deze APK-build (app/google-services.json ontbrak op GitHub). Voeg het GitHub Secret GOOGLE_SERVICES_JSON_BASE64 toe in je repository-instellingen en bouw een nieuwe release."
            raw.contains("Unable to resolve host", ignoreCase = true) ||
                raw.contains("network", ignoreCase = true) ->
                "Geen internetverbinding. De GymBro AI Coach heeft internet nodig."
            raw.contains("403") || raw.contains("App Check", ignoreCase = true) ->
                "AI-verificatie (App Check) mislukt: $raw"
            raw.isNotBlank() -> raw
            else -> "Er ging iets mis bij de GymBro AI Coach. Probeer het opnieuw."
        }
    }

    companion object {
        private const val AI_TAG = "GymBroAiViewModel"
    }

    class Factory(
        private val appContext: Context,
        private val repository: GymBroRepository,
        private val themePreferences: ThemePreferences,
        private val updateRepository: AppUpdateRepository,
        private val aiService: GymBroAiService
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GymBroViewModel(
                appContext = appContext.applicationContext,
                repository = repository,
                themePreferences = themePreferences,
                updateRepository = updateRepository,
                aiService = aiService
            ) as T
        }
    }
}
