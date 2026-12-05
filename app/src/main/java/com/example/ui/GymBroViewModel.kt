package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ThemePreferences
import com.example.data.model.EquipmentVariation
import com.example.data.model.Exercise
import com.example.data.model.ExerciseProgressStats
import com.example.data.model.LoggedSetEntry
import com.example.data.model.MuscleGroup
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutPlanItem
import com.example.data.model.WorkoutPlanWithItems
import com.example.data.model.WorkoutSessionSummary
import com.example.data.repository.GymBroRepository
import com.example.ui.theme.GymBroThemePreset
import com.example.ui.theme.currentGymBroPalette
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RestTimerState(
    val isVisible: Boolean = false,
    val exerciseName: String = "",
    val totalSeconds: Int = 90,
    val remainingSeconds: Int = 90,
    val isRunning: Boolean = false,
    val alertEnabled: Boolean = true,
    val completionCount: Int = 0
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
    val isCompleted: Boolean = false
)

data class ActiveWorkoutState(
    val planId: Long,
    val planName: String,
    val startedAt: Long,
    val elapsedSeconds: Int = 0,
    val sets: List<ActiveSetEntry> = emptyList()
) {
    val completedCount: Int get() = sets.count { it.isCompleted }
    val totalCount: Int get() = sets.size
    val totalCompletedVolumeKg: Double
        get() = sets.filter { it.isCompleted }.sumOf { it.weightKg * it.reps }
    val progress: Float
        get() = if (totalCount == 0) 0f else (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
}

class GymBroViewModel(
    private val repository: GymBroRepository,
    private val themePreferences: ThemePreferences
) : ViewModel() {

    private val _selectedTheme = MutableStateFlow(themePreferences.loadTheme())
    val selectedTheme: StateFlow<GymBroThemePreset> = _selectedTheme.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedMuscle = MutableStateFlow<MuscleGroup?>(null)
    val selectedMuscle: StateFlow<MuscleGroup?> = _selectedMuscle.asStateFlow()

    private val _lowerBackFriendlyOnly = MutableStateFlow(false)
    val lowerBackFriendlyOnly: StateFlow<Boolean> = _lowerBackFriendlyOnly.asStateFlow()

    private val _restTimer = MutableStateFlow(RestTimerState())
    val restTimer: StateFlow<RestTimerState> = _restTimer.asStateFlow()

    private val _activeWorkout = MutableStateFlow<ActiveWorkoutState?>(null)
    val activeWorkout: StateFlow<ActiveWorkoutState?> = _activeWorkout.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var timerJob: Job? = null
    private var workoutElapsedJob: Job? = null

    val allExercises: StateFlow<List<Exercise>> = repository.allExercises
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredExercises: StateFlow<List<Exercise>> = combine(
        repository.allExercises,
        _searchQuery,
        _selectedMuscle,
        _lowerBackFriendlyOnly
    ) { exercises, query, muscle, lowBackSafe ->
        val normalizedQuery = query.trim().lowercase()
        exercises.filter { exercise ->
            val matchesMuscle = muscle == null ||
                exercise.primaryMuscle == muscle ||
                muscle in exercise.secondaryMuscles
            val matchesSafety = !lowBackSafe || exercise.isLowerBackFriendly
            val matchesQuery = normalizedQuery.isEmpty() ||
                exercise.name.lowercase().contains(normalizedQuery) ||
                exercise.primaryMuscle.displayName.lowercase().contains(normalizedQuery) ||
                exercise.secondaryMuscles.any { it.displayName.lowercase().contains(normalizedQuery) } ||
                exercise.overloadZone.displayName.lowercase().contains(normalizedQuery) ||
                exercise.variations.any {
                    it.equipment.displayName.lowercase().contains(normalizedQuery) ||
                        it.equipment.shortLabel.lowercase().contains(normalizedQuery)
                }
            matchesMuscle && matchesSafety && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workoutPlans: StateFlow<List<WorkoutPlanWithItems>> = repository.allWorkoutPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    val recentSessions: StateFlow<List<WorkoutSessionSummary>> = repository.recentSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyMuscleVolumes: StateFlow<List<MuscleVolumeSummary>> = combine(
        workoutPlans,
        userProfile
    ) { plans, profile ->
        GymBroAnalytics.calculateWeeklyMuscleVolume(plans, profile)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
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

    fun applyMuscleFilterExact(muscle: MuscleGroup) {
        _selectedMuscle.value = muscle
        _searchQuery.value = ""
    }

    fun toggleLowerBackFriendly() {
        _lowerBackFriendlyOnly.update { !it }
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun selectTheme(preset: GymBroThemePreset) {
        if (_selectedTheme.value == preset) return
        themePreferences.saveTheme(preset)
        currentGymBroPalette = preset.palette
        _selectedTheme.value = preset
        _snackbarMessage.value = "Thema gewijzigd naar ${preset.displayName}"
    }

    // ==================== PLAN CRUD & DUPLICATION ====================

    fun createPlan(name: String, goal: String, onCreated: (Long) -> Unit = {}) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            val id = repository.createPlan(cleanName, goal.trim())
            _snackbarMessage.value = "Schema \"$cleanName\" aangemaakt"
            onCreated(id)
        }
    }

    fun updatePlan(planId: Long, name: String, goal: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            repository.updatePlan(planId, cleanName, goal.trim())
            _snackbarMessage.value = "Schema bijgewerkt"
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

    fun finishActiveWorkout() {
        val session = _activeWorkout.value ?: return
        val completed = session.sets.filter { it.isCompleted }
        if (completed.isEmpty()) {
            _snackbarMessage.value = "Vink minimaal 1 set af om je workout op te slaan"
            return
        }
        workoutElapsedJob?.cancel()
        val now = System.currentTimeMillis()
        val entries = completed.map {
            LoggedSetEntry(
                exerciseId = it.exerciseId,
                exerciseName = it.exerciseName,
                variation = it.variation,
                setNumber = it.setNumber,
                reps = it.reps,
                weightKg = it.weightKg,
                completedAt = now
            )
        }
        viewModelScope.launch {
            repository.saveWorkoutSession(
                planId = session.planId,
                planName = session.planName,
                startedAt = session.startedAt,
                completedSets = entries
            )
            _activeWorkout.value = null
            dismissRestTimer()
            val volText = "${session.totalCompletedVolumeKg.toInt()} kg"
            _snackbarMessage.value = "Workout opgeslagen! ${completed.size} sets • $volText volume"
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

    private fun launchWorkoutClock() {
        workoutElapsedJob?.cancel()
        workoutElapsedJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _activeWorkout.value ?: break
                _activeWorkout.value = current.copy(elapsedSeconds = current.elapsedSeconds + 1)
            }
        }
    }

    // ==================== REST TIMER WITH HAPTIC/SOUND ALERT ====================

    fun startRestTimer(exerciseName: String, seconds: Int) {
        val safeSeconds = seconds.coerceIn(15, 600)
        _restTimer.update { prev ->
            prev.copy(
                isVisible = true,
                exerciseName = exerciseName,
                totalSeconds = safeSeconds,
                remainingSeconds = safeSeconds,
                isRunning = true
            )
        }
        launchCountdownLoop()
    }

    fun toggleRestTimerAlerts() {
        _restTimer.update { it.copy(alertEnabled = !it.alertEnabled) }
    }

    fun toggleRestTimerRunning() {
        val current = _restTimer.value
        if (!current.isVisible) return
        if (current.remainingSeconds == 0) {
            resetRestTimer()
            return
        }
        val nextRunning = !current.isRunning
        _restTimer.update { it.copy(isRunning = nextRunning) }
        if (nextRunning) {
            launchCountdownLoop()
        } else {
            timerJob?.cancel()
        }
    }

    fun addRestSeconds(delta: Int) {
        _restTimer.update { state ->
            val updatedRemaining = (state.remainingSeconds + delta).coerceIn(0, 600)
            val updatedTotal = maxOf(state.totalSeconds, updatedRemaining)
            state.copy(
                totalSeconds = updatedTotal,
                remainingSeconds = updatedRemaining
            )
        }
    }

    fun resetRestTimer() {
        _restTimer.update {
            it.copy(
                remainingSeconds = it.totalSeconds,
                isRunning = true
            )
        }
        launchCountdownLoop()
    }

    fun dismissRestTimer() {
        timerJob?.cancel()
        _restTimer.update {
            RestTimerState(alertEnabled = it.alertEnabled, completionCount = it.completionCount)
        }
    }

    private fun launchCountdownLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _restTimer.value
                if (!current.isRunning || !current.isVisible) break
                if (current.remainingSeconds <= 1) {
                    _restTimer.update {
                        it.copy(
                            remainingSeconds = 0,
                            isRunning = false,
                            completionCount = it.completionCount + 1
                        )
                    }
                    break
                } else {
                    _restTimer.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
                }
            }
        }
    }

    class Factory(
        private val repository: GymBroRepository,
        private val themePreferences: ThemePreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GymBroViewModel(repository, themePreferences) as T
        }
    }
}
