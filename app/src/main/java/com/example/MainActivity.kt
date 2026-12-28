package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.GymBroAiService
import com.example.ai.configureAppCheck
import com.example.data.local.GymBroDatabase
import com.example.data.local.ThemePreferences
import com.example.data.repository.GymBroRepository
import com.example.ui.GymBroApp
import com.example.ui.GymBroViewModel
import com.example.ui.theme.GymBroTheme
import com.example.ui.theme.currentGymBroPalette
import com.example.update.AppUpdateRepository
import com.example.update.UpdatePreferences

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val themePreferences = ThemePreferences(applicationContext)
        currentGymBroPalette = themePreferences.loadThemeState().activePalette

        val database = GymBroDatabase.getInstance(applicationContext)
        val repository = GymBroRepository(
            exerciseDao = database.exerciseDao(),
            workoutPlanDao = database.workoutPlanDao(),
            userProfileDao = database.userProfileDao(),
            workoutLogDao = database.workoutLogDao(),
            bodyWeightDao = database.bodyWeightDao()
        )
        val updateRepository = AppUpdateRepository(UpdatePreferences(applicationContext))
        val aiService = GymBroAiService()
        val viewModelFactory = GymBroViewModel.Factory(
            appContext = applicationContext,
            repository = repository,
            themePreferences = themePreferences,
            updateRepository = updateRepository,
            aiService = aiService
        )

        setContent {
            val gymBroViewModel: GymBroViewModel = viewModel(factory = viewModelFactory)
            val themeState by gymBroViewModel.themeState.collectAsStateWithLifecycle()

            GymBroTheme(themeState = themeState) {
                GymBroApp(viewModel = gymBroViewModel)
            }
        }
    }
}
