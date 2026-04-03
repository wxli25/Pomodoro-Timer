# Pomodoro Timer

A clean, minimal Pomodoro timer app for Android built with Jetpack Compose. Track your focus sessions by activity, visualize your productivity trends, and stay motivated with a warm, distraction-free UI.

## Screenshots

> *(Add screenshots here)*

## Features

### Timer
- Start focused work sessions with a full-screen circular progress timer
- Pause, resume, or stop sessions at any time
- Runs as a foreground service with notifications — keeps ticking when the screen is off

### Tags
- Create custom activity tags (e.g. Read, Study, Work) with individual durations (1–180 min)
- Assign a color to each tag for visual identification across charts
- Swipe to delete tags; sessions from deleted tags are preserved

### Daily Stats (swipe right)
- Navigate day by day to review past sessions
- See completed vs. abandoned Pomodoro counts with a tomato icon grid
- Tag breakdown showing time spent and percentage per activity

### Summary (swipe left)
- Weekly bar chart with color-stacked segments per tag
- Today's focus time vs. this week's total, plus daily average
- Bottom calendar section with **Day / Week / Month** granularity toggle:
  - **Day** — session timeline for any day in the current week
  - **Week** — bar chart and totals for any past week
  - **Month** — week-by-week bars and totals for any past month

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM (ViewModel + StateFlow) |
| Database | Room (SQLite) |
| Preferences | DataStore |
| Navigation | Navigation Compose |
| Background | Foreground Service |

## Project Structure

```
app/src/main/java/com/pomodoro/timer/
├── data/
│   ├── local/          # Room database, DAOs, entities
│   ├── model/          # Domain models (Tag)
│   ├── preferences/    # DataStore user preferences
│   └── repository/     # SessionRepository, TagRepository
├── service/            # TimerForegroundService
└── ui/
    ├── components/     # CircularTimer, TomatoMascot, TagCard, PomoIcon
    ├── navigation/     # AppNavigation
    ├── screens/
    │   ├── focus/      # FocusScreen + FocusViewModel
    │   ├── main/       # MainScreen (3-page pager)
    │   ├── stats/      # DailyStatsScreen, SummaryScreen, StatsViewModel
    │   └── tags/       # TagsScreen + TagsViewModel
    └── theme/          # Colors, typography, theme
```

## Requirements

- Android 8.0+ (API 26)
- JDK 17 (for building)

## Building

Clone the repo and open in Android Studio, or build from the command line:

```bash
# Debug APK
./gradlew assembleDebug

# Install directly to a connected device
./gradlew installDebug
```

The output APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## Data Model

**Tag** — a named focus activity with a color and default duration.

**Session** — a single Pomodoro run, storing start/end time, duration in seconds, the associated tag, and whether it was completed or abandoned. Sessions from deleted tags are retained (tag reference set to null).

## License

MIT
