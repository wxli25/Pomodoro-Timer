package com.pomodoro.timer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pomodoro.timer.ui.navigation.AppNavigation
import com.pomodoro.timer.ui.theme.PomodoroTimerTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as PomodoroApplication

        setContent {
            PomodoroTimerTheme {
                AppNavigation(
                    tagRepository = app.tagRepository,
                    sessionRepository = app.sessionRepository,
                    userPreferences = app.userPreferences
                )
            }
        }
    }
}
