package com.pomodoro.timer.ui.screens.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pomodoro.timer.data.preferences.UserPreferences
import com.pomodoro.timer.data.repository.SessionRepository
import com.pomodoro.timer.data.repository.TagRepository
import com.pomodoro.timer.ui.screens.stats.DailyStatsScreen
import com.pomodoro.timer.ui.screens.stats.StatsViewModel
import com.pomodoro.timer.ui.screens.stats.SummaryScreen
import com.pomodoro.timer.ui.screens.timer.TimerScreen
import com.pomodoro.timer.ui.screens.timer.TimerViewModel

/**
 * Three-page pager:
 *   Page 0 (swipe right) → SummaryScreen  (bar chart + calendar)
 *   Page 1 (center)      → TimerScreen
 *   Page 2 (swipe left)  → DailyStatsScreen (pomodoro details)
 */
@Composable
fun MainScreen(
    tagRepository: TagRepository,
    sessionRepository: SessionRepository,
    userPreferences: UserPreferences,
    onNavigateToTags: () -> Unit,
    onStartFocus: (tagId: Long) -> Unit
) {
    val pagerState = rememberPagerState(initialPage = 1) { 3 }

    val timerViewModel: TimerViewModel = viewModel(
        factory = TimerViewModel.Factory(tagRepository, sessionRepository, userPreferences)
    )
    val statsViewModel: StatsViewModel = viewModel(
        factory = StatsViewModel.Factory(tagRepository, sessionRepository)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> SummaryScreen(viewModel = statsViewModel)
                1 -> TimerScreen(
                    viewModel = timerViewModel,
                    onStartFocus = onStartFocus,
                    onTagClick = onNavigateToTags
                )
                2 -> DailyStatsScreen(viewModel = statsViewModel)
                else -> Box(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
