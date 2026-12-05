package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.GymBroDatabase
import com.example.data.local.ThemePreferences
import com.example.data.repository.GymBroRepository
import com.example.ui.GymBroApp
import com.example.ui.GymBroViewModel
import com.example.ui.theme.GymBroTheme
import com.example.ui.theme.currentGymBroPalette

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val themePreferences = ThemePreferences(applicationContext)
        currentGymBroPalette = themePreferences.loadTheme().palette

        val database = GymBroDatabase.getInstance(applicationContext)
        val repository = GymBroRepository(
            exerciseDao = database.exerciseDao(),
            workoutPlanDao = database.workoutPlanDao(),
            userProfileDao = database.userProfileDao(),
            workoutLogDao = database.workoutLogDao()
        )
        val viewModelFactory = GymBroViewModel.Factory(repository, themePreferences)

        setContent {
            val gymBroViewModel: GymBroViewModel = viewModel(factory = viewModelFactory)
            val selectedTheme by gymBroViewModel.selectedTheme.collectAsStateWithLifecycle()

            GymBroTheme(themePreset = selectedTheme) {
                GymBroApp(viewModel = gymBroViewModel)
            }
        }
    }
}
