# Pomodoro Timer

A clean, minimal Pomodoro timer app for Android built with Jetpack Compose. Track your focus sessions by activity, visualize your productivity trends, and stay motivated with a warm, distraction-free UI.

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

## License

MIT
