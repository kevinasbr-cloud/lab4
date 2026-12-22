# Lab #4 — Calculator

An Android Standard Calculator app built in Kotlin with a Windows 11 Standard Calculator-inspired interface and a custom calculation engine written from scratch without third-party math or expression libraries.

## Features

- **Basic arithmetic**: addition (`+`), subtraction (`−`), multiplication (`×`), division (`÷`), chained operations, and repeated `=` evaluation.
- **Unary & utility functions**: percent (`%`), reciprocal (`¹/x`), square (`x²`), square root (`√x`), sign toggle (`±`), decimal input, backspace, clear entry (`CE`), and clear all (`C`).
- **Memory controls**: `MC`, `MR`, `M+`, `M−`, and `MS` (`MC` and `MR` are enabled only when a value is stored).
- **Error handling**: graceful `Cannot divide by zero` and `Invalid input` states with recovery on the next digit, decimal, or clear action.
- **State preservation**: preserves current input, pending operations, memory, and history across configuration changes via `onSaveInstanceState`.

## UI Design

- Inspired by the **Windows 11 Standard Calculator** layout using Material 3 (`Theme.Material3.DayNight.NoActionBar`).
- Edge-to-edge layout with light and dark theme palettes (`res/values/colors.xml` and `res/values-night/colors.xml`).
- Auto-sizing display text (`22sp`–`56sp`), expression preview line, memory row, and a 4×6 keypad grid.

## Calculation Engine

- Implemented in pure Kotlin inside [`CalculatorEngine.kt`](app/src/main/java/com/example/lab4/CalculatorEngine.kt).
- Manages input rules (up to 16 digits), operator chaining, repeated equals behavior, Windows-style percent calculation, memory state, and snapshot/restore.
- Formats output with `BigDecimal` rounding (up to 12 decimal places, trailing zeros stripped) and scientific notation for very small or large values (`< 1e-10` or `≥ 1e15`).

## Runtime History

- Keeps up to **50** recent calculations in memory during the app session (newest first) using a `RecyclerView` overlay panel scoped over the keypad ([`HistoryAdapter.kt`](app/src/main/java/com/example/lab4/HistoryAdapter.kt)).
- Supports tapping a history entry to load its result back into the display, clearing all history, and dismissing via the toggle button, scrim tap, or system Back button.

## Localization

- All user-facing labels, button captions, accessibility content descriptions, history messages, and error strings are defined in [`app/src/main/res/values/strings.xml`](app/src/main/res/values/strings.xml) so additional locales can be added under `res/values-<lang>/strings.xml` without changing Kotlin code.

## Project Structure

- `app/src/main/java/com/example/lab4/MainActivity.kt` — UI binding, click listeners, rendering, history overlay, and instance state saving/restoring.
- `app/src/main/java/com/example/lab4/CalculatorEngine.kt` — standalone calculation logic and state machine.
- `app/src/main/java/com/example/lab4/HistoryAdapter.kt` — `RecyclerView` adapter for runtime calculation history.
- `app/src/main/res/layout/activity_main.xml` & `item_history.xml` — calculator and history row layouts.
- `app/src/main/res/values/strings.xml` — localized string resources.
- `app/src/main/res/values/colors.xml` & `values-night/colors.xml` — light/dark palettes.

## Requirements & Build Instructions

- **Android Studio** (or JDK 11+ with the Android SDK)
- **Min SDK**: 24 · **Compile/Target SDK**: 37
- **AGP**: 9.4.1 · **Gradle**: 9.6.0

### Build from command line

```bash
# Linux / macOS
./gradlew assembleDebug

# Windows (PowerShell / CMD)
.\gradlew.bat assembleDebug
```

To install on a connected device or emulator:

```bash
./gradlew installDebug
```

Or open the project root in Android Studio, let Gradle sync, and click **Run**.
