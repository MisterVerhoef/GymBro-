package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import com.example.timer.RestTimerController
import com.example.timer.RestTimerForegroundService
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.model.ExerciseProgressStats
import com.example.ui.components.AiCoachBottomSheet
import com.example.ui.components.AppUpdateTopBanner
import com.example.ui.components.CustomThemeBuilderSheet
import com.example.ui.components.FloatingAiCoachButton
import com.example.ui.components.GitHubRepoConfigDialog
import com.example.ui.components.GymBroSplashOverlay
import com.example.ui.components.OledGlassBackdrop
import com.example.ui.components.PostWorkoutSummarySheet
import com.example.ui.components.ThemeSelectorBottomSheet
import com.example.ui.components.UpdateReleaseDetailSheet
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.ui.screens.ExerciseCatalogScreen
import com.example.ui.screens.ExerciseDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.WorkoutPlanDetailScreen
import com.example.ui.screens.WorkoutPlansScreen
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.OledBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VoltLime
import com.example.ui.theme.VoltLimeDark

const val ROUTE_PLANS = "plans"
const val ROUTE_EXERCISES = "exercises"
const val ROUTE_PROFILE = "profile"
const val ROUTE_PLAN_DETAIL = "plan_detail/{planId}"
const val ROUTE_EXERCISE_DETAIL = "exercise_detail/{exerciseId}"

private data class TopDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topDestinations = listOf(
    TopDestination(
        route = ROUTE_PLANS,
        labelRes = R.string.nav_plans,
        selectedIcon = Icons.AutoMirrored.Rounded.EventNote,
        unselectedIcon = Icons.AutoMirrored.Outlined.EventNote,
        testTag = "nav_tab_plans"
    ),
    TopDestination(
        route = ROUTE_EXERCISES,
        labelRes = R.string.nav_exercises,
        selectedIcon = Icons.Rounded.FitnessCenter,
        unselectedIcon = Icons.Outlined.FitnessCenter,
        testTag = "nav_tab_exercises"
    ),
    TopDestination(
        route = ROUTE_PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_tab_profile"
    )
)

@Composable
fun GymBroApp(viewModel: GymBroViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = currentRoute == ROUTE_PLANS ||
        currentRoute == ROUTE_EXERCISES ||
        currentRoute == ROUTE_PROFILE

    val plans by viewModel.workoutPlans.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val allExercises by viewModel.allExercises.collectAsStateWithLifecycle()
    val filteredExercises by viewModel.filteredExercises.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedMuscle by viewModel.selectedMuscle.collectAsStateWithLifecycle()
    val selectedEquipment by viewModel.selectedEquipment.collectAsStateWithLifecycle()
    val lowerBackFriendlyOnly by viewModel.lowerBackFriendlyOnly.collectAsStateWithLifecycle()
    val restTimer by viewModel.restTimer.collectAsStateWithLifecycle()
    val recentSessions by viewModel.recentSessions.collectAsStateWithLifecycle()
    val weeklyMuscleVolumes by viewModel.weeklyMuscleVolumes.collectAsStateWithLifecycle()
    val weeklyOverview by viewModel.weeklyOverview.collectAsStateWithLifecycle()
    val activeWorkout by viewModel.activeWorkout.collectAsStateWithLifecycle()
    val overloadSuggestions by viewModel.overloadSuggestions.collectAsStateWithLifecycle()
    val workoutConsistency by viewModel.workoutConsistency.collectAsStateWithLifecycle()
    val bodyWeightLogs by viewModel.bodyWeightLogs.collectAsStateWithLifecycle()
    val completedWorkoutReport by viewModel.completedWorkoutReport.collectAsStateWithLifecycle()
    val themeState by viewModel.themeState.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val apkInstallState by viewModel.apkInstallState.collectAsStateWithLifecycle()
    val aiCoachState by viewModel.aiCoachState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    var showThemeSheet by remember { mutableStateOf(false) }
    var showCustomThemeBuilder by remember { mutableStateOf(false) }
    var showAiCoachSheet by remember { mutableStateOf(false) }
    var showUpdateReleaseSheet by remember { mutableStateOf(false) }
    var showRepoConfigDialog by remember { mutableStateOf(false) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackupToUri(context.contentResolver, uri)
        }
    }

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.restoreBackupFromUri(context.contentResolver, uri)
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    var hasPromptedNotificationPermission by rememberSaveable { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.syncRestTimerNotificationService()
        }
    }

    LaunchedEffect(restTimer.isRunning) {
        if (restTimer.isRunning &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !hasPromptedNotificationPermission &&
            !RestTimerForegroundService.hasNotificationPermission(context)
        ) {
            hasPromptedNotificationPermission = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Re-sync monotonic rest timer immediately whenever the user returns from background / lock screen
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.syncRestTimerOnResume()
                viewModel.syncWorkoutClockOnResume()
                viewModel.refreshInstallPermissionOnResume(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Trigger haptic + sound alert when rest timer hits 00:00 (deduplicated with background service)
    LaunchedEffect(restTimer.completionCount) {
        if (restTimer.completionCount > 0 &&
            restTimer.alertEnabled &&
            RestTimerController.consumeAlertIfNeeded(restTimer.completionCount)
        ) {
            RestTimerFeedbackHelper.triggerRestComplete(context)
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    var showSplash by rememberSaveable { mutableStateOf(true) }

    Box(modifier = Modifier.fillMaxSize()) {
        OledGlassBackdrop {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail && isTopLevel) {
                    NavigationRail(
                        containerColor = GlassSurfaceDark.copy(alpha = 0.85f),
                        contentColor = PureWhite,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(24.dp))
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = VoltLimeDark,
                                    selectedTextColor = VoltLime,
                                    indicatorColor = VoltLime,
                                    unselectedIconColor = MutedSlate,
                                    unselectedTextColor = MutedSlate
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.statusBars,
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = GlassSurfaceElevated,
                                contentColor = VoltLime,
                                shape = RoundedCornerShape(16.dp)
                            )
                        }
                    },
                    bottomBar = {
                        if (!useNavigationRail && isTopLevel) {
                            LiquidGlassBottomBar(
                                currentRoute = currentRoute,
                                onSelectRoute = ::navigateTopLevel
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            if (isTopLevel) {
                                AppUpdateTopBanner(
                                    visible = updateState.shouldShowBanner,
                                    release = updateState.availableRelease,
                                    onOpenDetails = { showUpdateReleaseSheet = true },
                                    onDismiss = viewModel::dismissUpdateBanner
                                )
                            }

                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_PLANS,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                composable(ROUTE_PLANS) {
                            WorkoutPlansScreen(
                                plans = plans,
                                totalExercisesInDb = allExercises.size,
                                weeklyOverview = weeklyOverview,
                                weeklyVolumes = weeklyMuscleVolumes,
                                recentSessions = recentSessions,
                                workoutConsistency = workoutConsistency,
                                onOpenPlan = { planId ->
                                    navController.navigate("plan_detail/$planId")
                                },
                                onStartWorkoutFromWeek = { plan ->
                                    viewModel.startWorkout(plan)
                                    navController.navigate("plan_detail/${plan.id}")
                                },
                                onTogglePlanWeekday = viewModel::togglePlanWeekday,
                                onCreatePlan = { name, goal, days, onCreated ->
                                    viewModel.createPlan(name, goal, days, onCreated)
                                },
                                onUpdatePlan = viewModel::updatePlan,
                                onDuplicatePlan = viewModel::duplicatePlan,
                                onDeletePlan = viewModel::deletePlan,
                                onDeleteSession = viewModel::deleteWorkoutSession,
                                onSelectVolumeMuscle = { muscle ->
                                    viewModel.applyMuscleFilterExact(muscle)
                                    navigateTopLevel(ROUTE_EXERCISES)
                                },
                                onOpenCatalog = { navigateTopLevel(ROUTE_EXERCISES) },
                                onOpenThemePicker = { showThemeSheet = true }
                            )
                        }

                        composable(ROUTE_EXERCISES) {
                            ExerciseCatalogScreen(
                                exercises = filteredExercises,
                                totalCatalogCount = allExercises.size,
                                searchQuery = searchQuery,
                                selectedMuscle = selectedMuscle,
                                selectedEquipment = selectedEquipment,
                                lowerBackFriendlyOnly = lowerBackFriendlyOnly,
                                plans = plans,
                                userProfile = userProfile,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onSelectMuscle = viewModel::selectMuscleFilter,
                                onSelectEquipment = viewModel::selectEquipmentFilter,
                                onToggleLowerBackFriendly = viewModel::toggleLowerBackFriendly,
                                onResetFilters = viewModel::resetCatalogFilters,
                                onOpenExercise = { exerciseId ->
                                    navController.navigate("exercise_detail/$exerciseId")
                                },
                                onAddExerciseToPlan = viewModel::addExerciseToPlan,
                                onCreatePlanAndAddExercise = viewModel::createPlanAndAddExercise,
                                onCreateCustomExercise = viewModel::addCustomExercise
                            )
                        }

                        composable(ROUTE_PROFILE) {
                            ProfileScreen(
                                profile = userProfile,
                                themeState = themeState,
                                updateState = updateState,
                                bodyWeightLogs = bodyWeightLogs,
                                onLogBodyWeight = viewModel::addBodyWeightEntry,
                                onDeleteBodyWeight = viewModel::deleteBodyWeightEntry,
                                onExportBackup = {
                                    val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                                    exportBackupLauncher.launch("gymbro_backup_$stamp.json")
                                },
                                onRestoreBackup = {
                                    restoreBackupLauncher.launch(
                                        arrayOf("application/json", "text/plain", "*/*")
                                    )
                                },
                                onSelectTheme = viewModel::selectTheme,
                                onOpenCustomThemeBuilder = { showCustomThemeBuilder = true },
                                onCheckUpdates = { viewModel.checkForUpdates(silent = false) },
                                onOpenRepoConfig = { showRepoConfigDialog = true },
                                onOpenReleaseSheet = { showUpdateReleaseSheet = true },
                                onSaveProfile = viewModel::saveUserProfile
                            )
                        }

                        composable(
                            route = ROUTE_PLAN_DETAIL,
                            arguments = listOf(navArgument("planId") { type = NavType.LongType })
                        ) { entry ->
                            val planId = entry.arguments?.getLong("planId") ?: 0L
                            val planFlow = remember(planId) { viewModel.observePlan(planId) }
                            val plan by planFlow.collectAsStateWithLifecycle(initialValue = null)

                            WorkoutPlanDetailScreen(
                                plan = plan,
                                allExercises = allExercises,
                                userProfile = userProfile,
                                restTimerState = restTimer,
                                activeWorkout = activeWorkout,
                                overloadSuggestions = overloadSuggestions,
                                onBack = { navController.popBackStack() },
                                onUpdatePlan = viewModel::updatePlan,
                                onDuplicatePlan = viewModel::duplicatePlan,
                                onDeletePlan = viewModel::deletePlan,
                                onOpenExerciseDetail = { exerciseId ->
                                    navController.navigate("exercise_detail/$exerciseId")
                                },
                                onAddExerciseToPlan = viewModel::addExerciseToPlan,
                                onUpdatePlanExercise = viewModel::updatePlanExercise,
                                onSwapPlanExercise = viewModel::swapPlanExercise,
                                onRemovePlanExercise = viewModel::removePlanExercise,
                                onMovePlanExercise = viewModel::movePlanExercise,
                                onStartWorkout = viewModel::startWorkout,
                                onToggleActiveSet = viewModel::toggleActiveSetCompleted,
                                onUpdateActiveSet = viewModel::updateActiveSetMetrics,
                                onToggleWarmup = viewModel::toggleActiveSetWarmup,
                                onSetRpe = viewModel::setActiveSetRpe,
                                onAddActiveSet = viewModel::addActiveSet,
                                onRemoveActiveSet = viewModel::removeActiveSet,
                                onApplyOverload = viewModel::applyOverloadSuggestionToActiveExercise,
                                onFinishWorkout = viewModel::finishActiveWorkout,
                                onCancelWorkout = viewModel::cancelActiveWorkout,
                                onStartRestTimer = viewModel::startRestTimer,
                                onToggleRestTimer = viewModel::toggleRestTimerRunning,
                                onAddRest15 = { viewModel.addRestSeconds(15) },
                                onResetRestTimer = viewModel::resetRestTimer,
                                onToggleRestAlerts = viewModel::toggleRestTimerAlerts,
                                onDismissRestTimer = viewModel::dismissRestTimer,
                                modifier = Modifier.navigationBarsPadding()
                            )
                        }

                        composable(
                            route = ROUTE_EXERCISE_DETAIL,
                            arguments = listOf(navArgument("exerciseId") { type = NavType.StringType })
                        ) { entry ->
                            val exerciseId = entry.arguments?.getString("exerciseId").orEmpty()
                            val exerciseFlow = remember(exerciseId) { viewModel.observeExercise(exerciseId) }
                            val exercise by exerciseFlow.collectAsStateWithLifecycle(initialValue = null)
                            val progressFlow = remember(exerciseId) { viewModel.observeExerciseProgress(exerciseId) }
                            val progressStats by progressFlow.collectAsStateWithLifecycle(
                                initialValue = ExerciseProgressStats(
                                    personalRecordKg = 0.0,
                                    bestSetVolumeKg = 0.0,
                                    totalLoggedSets = 0,
                                    historyPoints = emptyList()
                                )
                            )

                            ExerciseDetailScreen(
                                exercise = exercise,
                                allExercises = allExercises,
                                progressStats = progressStats,
                                plans = plans,
                                userProfile = userProfile,
                                onBack = { navController.popBackStack() },
                                onOpenAlternative = { altId ->
                                    navController.navigate("exercise_detail/$altId")
                                },
                                onDeleteCustomExercise = { id, name ->
                                    viewModel.deleteCustomExercise(id, name)
                                    navController.popBackStack()
                                },
                                onAddExerciseToPlan = viewModel::addExerciseToPlan,
                                onCreatePlanAndAddExercise = viewModel::createPlanAndAddExercise,
                                modifier = Modifier.navigationBarsPadding()
                            )
                        }
                            }
                        }

                        // Floating AI Coach button on all 3 main screens (zero overlap with existing FABs)
                        if (isTopLevel) {
                            val fabAlignment = if (currentRoute == ROUTE_PLANS) {
                                Alignment.BottomStart
                            } else {
                                Alignment.BottomEnd
                            }
                            FloatingAiCoachButton(
                                isBusy = aiCoachState.isStreaming || aiCoachState.isGeneratingPlan,
                                onClick = { showAiCoachSheet = true },
                                modifier = Modifier
                                    .align(fabAlignment)
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }
        }

        GymBroSplashOverlay(
            visible = showSplash,
            onFinished = { showSplash = false }
        )

        if (showThemeSheet) {
            ThemeSelectorBottomSheet(
                themeState = themeState,
                onDismiss = { showThemeSheet = false },
                onSelectTheme = { preset ->
                    viewModel.selectTheme(preset)
                },
                onOpenCustomBuilder = {
                    showThemeSheet = false
                    showCustomThemeBuilder = true
                }
            )
        }

        if (showCustomThemeBuilder) {
            CustomThemeBuilderSheet(
                initialColors = themeState.customColors,
                onDismiss = { showCustomThemeBuilder = false },
                onApply = { colors ->
                    viewModel.saveCustomTheme(colors)
                    showCustomThemeBuilder = false
                }
            )
        }

        if (showAiCoachSheet) {
            AiCoachBottomSheet(
                state = aiCoachState,
                userProfile = userProfile,
                planCount = plans.size,
                weeklyVolumes = weeklyMuscleVolumes,
                onSendMessage = viewModel::sendAiCoachMessage,
                onGeneratePlan = viewModel::generateAiWorkoutPlan,
                onSaveGeneratedPlan = { messageId, preview ->
                    viewModel.saveGeneratedAiPlan(messageId, preview)
                },
                onOpenSavedPlan = { planId ->
                    showAiCoachSheet = false
                    navController.navigate("plan_detail/$planId")
                },
                onRetry = viewModel::retryLastAiPrompt,
                onResetChat = viewModel::resetAiCoachChat,
                onDismiss = { showAiCoachSheet = false }
            )
        }

        val availableRelease = updateState.availableRelease
        if (showUpdateReleaseSheet && availableRelease != null) {
            UpdateReleaseDetailSheet(
                currentVersion = updateState.currentVersion,
                release = availableRelease,
                apkInstallState = apkInstallState,
                onStartInAppUpdate = { viewModel.startInAppUpdate(context) },
                onCancelInAppUpdate = viewModel::cancelInAppUpdate,
                onInstallReadyApk = { viewModel.installDownloadedApk(context) },
                onOpenInstallPermission = { viewModel.openInstallPermissionSettings(context) },
                onCreateBackupFirst = {
                    val stamp = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US)
                        .format(java.util.Date())
                    exportBackupLauncher.launch("gymbro-backup-$stamp.json")
                },
                onDismiss = {
                    showUpdateReleaseSheet = false
                    viewModel.resetApkInstallState()
                }
            )
        }

        if (showRepoConfigDialog) {
            GitHubRepoConfigDialog(
                initialRepo = updateState.repoSlug,
                onDismiss = { showRepoConfigDialog = false },
                onSave = viewModel::saveUpdateRepoSlug
            )
        }

        val workoutReport = completedWorkoutReport
        if (workoutReport != null) {
            PostWorkoutSummarySheet(
                report = workoutReport,
                onAskAiDebrief = {
                    val prSummary = if (workoutReport.brokenPrs.isEmpty()) {
                        "geen nieuwe PR's"
                    } else {
                        workoutReport.brokenPrs.joinToString(", ") {
                            "${it.exerciseName} (${it.newWeightKg} kg)"
                        }
                    }
                    val debriefPrompt = "Ik heb net '${workoutReport.planName}' afgerond: " +
                        "${workoutReport.workingSets} werksets, ${workoutReport.totalVolumeKg.toInt()} kg volume, " +
                        "${(workoutReport.durationSeconds / 60).coerceAtLeast(1)} minuten, PR's: $prSummary. " +
                        "Geef een korte nabespreking en concrete tip voor de volgende keer!"
                    viewModel.dismissCompletedWorkoutReport()
                    showAiCoachSheet = true
                    viewModel.sendAiCoachMessage(debriefPrompt)
                },
                onDismiss = viewModel::dismissCompletedWorkoutReport
            )
        }
    }
}

@Composable
private fun LiquidGlassBottomBar(
    currentRoute: String?,
    onSelectRoute: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, OledBlack.copy(alpha = 0.92f))
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            GlassSurfaceElevated.copy(alpha = 0.88f),
                            GlassSurfaceDark.copy(alpha = 0.94f)
                        )
                    )
                )
                .border(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(
                            GlassBorderBright.copy(alpha = 0.35f),
                            CyberCyan.copy(alpha = 0.25f),
                            VoltLime.copy(alpha = 0.35f)
                        )
                    ),
                    RoundedCornerShape(50)
                )
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            topDestinations.forEach { dest ->
                val selected = currentRoute == dest.route
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) VoltLime else Color.Transparent)
                        .testTag(dest.testTag)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = VoltLime),
                            onClick = { onSelectRoute(dest.route) }
                        )
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = stringResource(dest.labelRes),
                        tint = if (selected) VoltLimeDark else PureWhite.copy(alpha = 0.75f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(dest.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) VoltLimeDark else PureWhite.copy(alpha = 0.78f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
