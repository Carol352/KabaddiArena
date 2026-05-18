# Kabaddi Arena

Kabaddi Arena is a Kotlin Android app for local Matti kabaddi players and coaches. It logs match actions quickly, calculates player performance stats, stores match history in Room DB, shows a court heatmap, and shares a performance card image.

## Features

- Start a match with opponent name and date.
- Fast live logger for raids and tackles.
- Undo the latest accidental tap.
- Court layout heatmap with successful and failed action markers.
- Dynamic stats: total points, raid success, tackle success, weak zone.
- Point graph for match momentum.
- Simulated best-raid video link.
- Shareable performance card image.
- Room database storage for match-wise history.

## Tech Stack

- Kotlin
- Jetpack Compose
- Room DB
- AndroidX FileProvider share intent
- MVVM-style ViewModel and repository

## Build

```powershell
gradle :app:assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```
