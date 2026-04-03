package com.pomodoro.timer

import android.app.Application
import androidx.room.Room
import com.pomodoro.timer.data.local.AppDatabase
import com.pomodoro.timer.data.local.TagEntity
import com.pomodoro.timer.data.preferences.UserPreferences
import com.pomodoro.timer.data.repository.SessionRepository
import com.pomodoro.timer.data.repository.TagRepository
import com.pomodoro.timer.ui.theme.TagCyan
import com.pomodoro.timer.ui.theme.TagGold
import com.pomodoro.timer.ui.theme.TagGreen
import com.pomodoro.timer.ui.theme.TagOrangeRed
import com.pomodoro.timer.ui.theme.TagYellowGreen
import androidx.compose.ui.graphics.toArgb
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PomodoroApplication : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var tagRepository: TagRepository
        private set

    lateinit var sessionRepository: SessionRepository
        private set

    lateinit var userPreferences: UserPreferences
        private set

    override fun onCreate() {
        super.onCreate()

        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "pomodoro_db"
        ).build()

        tagRepository = TagRepository(database.tagDao())
        sessionRepository = SessionRepository(database.sessionDao())
        userPreferences = UserPreferences(applicationContext)

        // Seed default tags on first launch
        CoroutineScope(Dispatchers.IO).launch {
            if (tagRepository.getCount() == 0) {
                val defaults = listOf(
                    TagEntity(name = "Read", colorArgb = TagYellowGreen.toArgb(), durationMinutes = 30),
                    TagEntity(name = "Focus", colorArgb = TagOrangeRed.toArgb(), durationMinutes = 25),
                    TagEntity(name = "Study", colorArgb = TagCyan.toArgb(), durationMinutes = 45),
                    TagEntity(name = "Fitness", colorArgb = TagGold.toArgb(), durationMinutes = 10),
                    TagEntity(name = "Work", colorArgb = TagGreen.toArgb(), durationMinutes = 25)
                )
                database.tagDao().insertTags(defaults)
            }
        }
    }
}
