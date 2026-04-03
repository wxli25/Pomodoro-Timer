package com.pomodoro.timer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pomodoro.timer.data.preferences.UserPreferences
import com.pomodoro.timer.data.repository.SessionRepository
import com.pomodoro.timer.data.repository.TagRepository
import com.pomodoro.timer.ui.screens.focus.FocusScreen
import com.pomodoro.timer.ui.screens.focus.FocusViewModel
import com.pomodoro.timer.ui.screens.main.MainScreen
import com.pomodoro.timer.ui.screens.tags.TagsScreen
import com.pomodoro.timer.ui.screens.tags.TagsViewModel

sealed class Screen(val route: String) {
    object Main : Screen("main")
    object Tags : Screen("tags")
    object Focus : Screen("focus/{tagId}") {
        fun createRoute(tagId: Long) = "focus/$tagId"
    }
}

@Composable
fun AppNavigation(
    tagRepository: TagRepository,
    sessionRepository: SessionRepository,
    userPreferences: UserPreferences
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Main.route) {

        composable(Screen.Main.route) {
            MainScreen(
                tagRepository = tagRepository,
                sessionRepository = sessionRepository,
                userPreferences = userPreferences,
                onNavigateToTags = { navController.navigate(Screen.Tags.route) },
                onStartFocus = { tagId -> navController.navigate(Screen.Focus.createRoute(tagId)) }
            )
        }

        composable(Screen.Tags.route) {
            val tagsViewModel: TagsViewModel = viewModel(
                factory = TagsViewModel.Factory(tagRepository, userPreferences)
            )
            TagsScreen(
                viewModel = tagsViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Focus.route,
            arguments = listOf(navArgument("tagId") { type = NavType.LongType })
        ) { backStackEntry ->
            val tagId = backStackEntry.arguments?.getLong("tagId") ?: return@composable

            val tagsViewModel: TagsViewModel = viewModel(
                factory = TagsViewModel.Factory(tagRepository, userPreferences)
            )
            val state by tagsViewModel.uiState.collectAsState()
            val tag = state.tags.find { it.id == tagId }

            if (tag != null) {
                val focusViewModel: FocusViewModel = viewModel(
                    factory = FocusViewModel.Factory(sessionRepository)
                )
                FocusScreen(
                    tag = tag,
                    viewModel = focusViewModel,
                    onFinish = { navController.popBackStack() }
                )
            }
        }
    }
}
