# MADT Lab #4 — AI Session Summary

**Project:** Android Standard Calculator (`lab4`)  
**Workspace:** `c:\Users\kevin\AndroidStudioProjects\lab4`  
**GitHub Repository:** https://github.com/kevinasbr-cloud/lab4  
**Initial Commit:** `bcda5a2` — `Initial commit: Android Standard Calculator (Lab 4)`  
**Date:** December 22, 2026 (Local time: UTC+2)  
**Model:** Gemini Helium (Medium)

---

## 1. Session Separation Overview

Each distinct phase of Lab #4 was kept in its own dedicated session to keep context clean, enforce strict scope boundaries, and make the workflow easy to audit for Moodle submission.

| # | Session ID | Title | Time (UTC+2) | Purpose / Phase | Workspace / Project | Status |
|---|------------|-------|--------------|-----------------|---------------------|--------|
| 0 | `d92a22e4-c582-4328-b5de-5162ad94dca8` | Android Calculator App Implementation Plan | 22:22 – 22:22 | Accidental start in wrong project (cancelled immediately) | Lab #2/#3 project (`e7a039ac-...`) | Cancelled (no edits) |
| 1 | `e783f170-2993-4585-811c-c7d9bdb47061` | Android Calculator App Implementation Plan | 22:23 – 22:25 | Requirements Q&A (`/grill-me`), plan approval, full app implementation | Lab #4 (`a8d355bc-...`) | Completed |
| 2 | `71d3de15-b4cd-4fb5-a5b6-936c5d8bd0b3` | Android Calculator App Bug Fixes | 22:42 – 22:43 | Focused code review; identify & fix top 2 highest-priority issues only | Lab #4 (`a8d355bc-...`) | Completed |
| 3 | `883ded8c-93e7-4275-a1c5-c7948e57ca00` | Calculator App README And Description | 22:46 – 22:46 | Create `README.md` and copy-paste GitHub repository description | Lab #4 (`a8d355bc-...`) | Completed |
| 4 | `afb7aa84-de9a-4c25-b97c-c0cbf1a3ec70` | Initialize And Push Git Repo | 22:48 – 22:49 | Git init, `.gitignore` audit, create public GitHub repo, commit & push | Lab #4 (`a8d355bc-...`) | Completed |
| 5 | `d61c8ce7-3501-4a0a-b49f-1c9dd96b6d36` | Creating Session Summary Markdown | 22:50 – ongoing | Compile this `SESSION_SUMMARY.md` for Moodle upload | Lab #4 (`a8d355bc-...`) | Current session |

---

## 2. Key User Decisions & Constraints

These decisions guided the implementation across all sessions:

### Architectural & Design Decisions (Session 1 — `/grill-me` Q&A)
| Question | User Choice |
|----------|-------------|
| Color theme | **Follow system DayNight** (light & dark Windows-style palettes) |
| Memory row (`MC`, `MR`, `M+`, `M-`, `MS`) | **Fully functional** (`MC`/`MR` disabled until `MS`/`M+`/`M-` stores a value) |
| History panel behavior | **Overlay / bottom-sheet panel over the keypad**; tapping an item loads its result |
| Landscape orientation | **Single responsive layout** (state + history preserved on rotation) |

### Explicit Workflow Constraints Set by User
- **No third-party math/expression libraries:** All calculation logic implemented from scratch in a separate reusable Kotlin class (`CalculatorEngine.kt`).
- **Windows Standard Calculator layout:** Top expression line + large current value display, history toggle icon, memory row (`MC`, `MR`, `M+`, `M-`, `MS`), and 4×6 button grid (`%`, `CE`, `C`, backspace, `1/x`, `x²`, `√x`, `÷`, `7–9`, `×`, `4–6`, `−`, `1–3`, `+`, `±`, `0`, `.`, `=`).
- **Localization:** All button labels, titles, error messages, and accessibility content descriptions placed in `res/values/strings.xml` (no hard-coded UI strings).
- **Graceful edge-case handling:** Division by zero (`÷ 0`, `1/0`), negative square root, and later non-finite overflow guards.
- **No Gradle builds or emulator runs by the agent:** Build/run verification kept manually in Android Studio.
- **Targeted review discipline:** Code review session restricted to listing and fixing **only the top 2 highest-priority issues**, without refactoring unrelated files.

---

## 3. Session-by-Session Breakdown

### Session 0 — `d92a22e4-c582-4328-b5de-5162ad94dca8` (Cancelled)
- **User Input 1 (22:22):** Same `/grill-me` Lab #4 prompt pasted while the previous Lab #2/#3 workspace was still active.
- **Agent Action:** Inspected project files and presented clarifying questions via `ask_question`.
- **User Input 2 (22:22):**
  > `cancel everything`
- **Outcome:** Stopped immediately with zero files created or modified. Work was then restarted cleanly inside the dedicated `lab4` project in Session 1.

---

### Session 1 — `e783f170-2993-4585-811c-c7d9bdb47061` (Planning & Implementation)
- **User Input 1 (22:23):**
  > `/grill-me` prompt specifying MADT Lab #4 Calculator requirements: Windows Standard Calculator layout, from-scratch separate calculation module (no third-party math libs), runtime calculation history drawer/panel preserved across rotation, `strings.xml` localization, edge-case handling, no Gradle builds/emulator runs, and clarifying questions + concise plan before writing files.
- **User Decision (22:24 — Q&A answers):** Selected the 4 recommended options summarized in Section 2 (DayNight theme, fully functional memory buttons, overlay history panel with tap-to-load, single responsive layout with rotation state preservation).
- **User Input 2 (22:24):**
  > `yes` (approved the presented implementation plan)
- **Outcome:** Implemented the full Calculator app without running Gradle builds or emulator tests:
  - `app/src/main/java/com/example/lab4/CalculatorEngine.kt` — Pure Kotlin engine handling binary ops (`+`, `−`, `×`, `÷`, repeated `=`), unary ops (`1/x`, `x²`, `√x`, contextual `%`, `±`), editing (digits, `.`, backspace, `CE`, `C`), memory (`MC`, `MR`, `M+`, `M−`, `MS`), error handling, runtime history (up to 50 entries, newest first), and snapshot/restore.
  - `app/src/main/java/com/example/lab4/HistoryAdapter.kt` — `RecyclerView.Adapter` for history items with tap-to-load callback.
  - `app/src/main/java/com/example/lab4/MainActivity.kt` — Connects UI controls to `CalculatorEngine`, manages history overlay & scrim/Back dismissal, and saves/restores state via `onSaveInstanceState`.
  - `app/src/main/res/layout/activity_main.xml` & `item_history.xml` — Calculator keypad layout and history row layout.
  - `app/src/main/res/values/strings.xml` — All UI strings, labels, errors, and content descriptions.
  - `app/src/main/res/values/colors.xml`, `values-night/colors.xml`, `values/themes.xml`, `values-night/themes.xml` — Material 3 DayNight Windows 11-inspired palettes and styles.
  - `app/src/main/res/color/calc_memory_text.xml` — Enabled/disabled text colors for `MC` / `MR`.
  - `app/src/main/res/drawable/ic_history.xml`, `ic_backspace.xml`, `ic_delete.xml` — Vector icons.

---

### Session 2 — `71d3de15-b4cd-4fb5-a5b6-936c5d8bd0b3` (Code Review & Top 2 Fixes)
- **User Input (22:42):**
  > Review the Lab #4 Calculator Android app (focus on the custom calculation engine, edge cases like division by zero / negative sqrt / chained operations, runtime history preservation on rotation, and `strings.xml` localization). List the top 2 highest-priority issues with brief reasons, and implement ONLY those two fixes. Do not refactor unrelated files and do not run Gradle builds.
- **Top 2 Issues Identified & Fixed (strictly in `CalculatorEngine.kt`):**
  1. **Chained operations dropping pending operator after unary ops or `MR`:** `onReciprocal()`, `onSquare()`, `onSquareRoot()`, and `onMemoryRecall()` set `isNewEntry = true`, causing `onOperator()` to skip evaluating `pendingOperator` (e.g., `5 + 9 √ × 2 =` produced `6` instead of `16`).
     - *Fix:* Added `hasRightOperand` state (initialized from `!snapshot.isNewEntry` in `restoreSnapshot()` so `MainActivity.kt` and `Snapshot` stayed untouched) and updated `onOperator()` to check `hasRightOperand`.
  2. **Missing non-finite (`Infinity`/overflow) checks in `onReciprocal()` and `onPercent()`:** Very small operands in `1/x` or very large operands in `%` could leak `"Infinity"` into the display and history.
     - *Fix:* Added `!result.isFinite()` guards triggering `ErrorType.INVALID_INPUT` in both `onReciprocal()` and `onPercent()`.
- **Verified Untouched:** Division by zero, negative `sqrt`, rotation state preservation in `MainActivity.kt`, and `strings.xml` localization were already properly handled.
- **Scope Respected:** Only `CalculatorEngine.kt` edited; no unrelated refactors; no Gradle builds run.

---

### Session 3 — `883ded8c-93e7-4275-a1c5-c7948e57ca00` (Documentation)
- **User Input (22:46):**
  > Create a concise `README.md` for this Lab #4 Calculator app (purpose, features, Windows Standard Calculator-inspired UI, custom from-scratch calculation engine, runtime history, `strings.xml` localization, build instructions) and give me a 1–2 sentence GitHub repository description I can copy-paste.
- **Outcome:**
  - Created [`README.md`](README.md) documenting purpose, features, UI design, custom `CalculatorEngine`, runtime history overlay, `strings.xml` localization, project structure, and command-line/Android Studio build instructions.
  - Provided a 2-sentence copy-paste GitHub repository description.

---

### Session 4 — `afb7aa84-de9a-4c25-b97c-c0cbf1a3ec70` (Git & GitHub Publishing)
- **User Input (22:48):**
  > Initialize Git if needed, verify `.gitignore` excludes `local.properties` and build artifacts, create a public GitHub repo under `kevinasbr-cloud` using `gh`, commit all appropriate files with a clear message, and push.
- **Outcome:**
  - Verified `.gitignore` and `app/.gitignore` excluded `local.properties`, `.gradle`, `/build`, `app/build`, and `.idea/workspace.xml`; added `build/` and `.kotlin/` to root `.gitignore` so `.kotlin/sessions` and nested `build/` directories are excluded.
  - Set local Git author identity to `kevinasbr-cloud <332148948+kevinasbr-cloud@users.noreply.github.com>`.
  - Initialized repository, committed 48 files as `bcda5a2` (`Initial commit: Android Standard Calculator (Lab 4)`).
  - Created public repository https://github.com/kevinasbr-cloud/lab4 and pushed `main` to `origin/main`.

---

### Session 5 — `d61c8ce7-3501-4a0a-b49f-1c9dd96b6d36` (Session Summary for Moodle)
- **User Input (22:50):**
  > Create `SESSION_SUMMARY.md` summarizing the sessions used for MADT Lab #4 (`<@ListOfsessions>`), emphasizing my user inputs, decisions, and session separation for Moodle upload.
- **Outcome:** Generated this `SESSION_SUMMARY.md` from the verified local conversation metadata, transcripts, and repository state.

---

## 4. Why Session Separation Matters Here

1. **Clean phase boundaries:** Planning/implementation (Session 1), code review (Session 2), documentation (Session 3), Git/GitHub publishing (Session 4), and Moodle summary generation (Session 5) each ran independently so later tasks could not accidentally alter code or mix context.
2. **Project isolation:** When Lab #4 was mistakenly started in the Lab #2/#3 project (`d92a22e4-...`), it was immediately cancelled before any edits occurred and restarted cleanly in the dedicated `lab4` workspace (`e783f170-...`).
3. **Traceable review:** Running the code review in a fresh session (Session 2) ensured an unbiased check of the generated code and enforced the "fix ONLY the top 2 issues" constraint strictly within `CalculatorEngine.kt`.
4. **Safe publishing:** Keeping Git/GitHub initialization in its own session (Session 4) ensured `.gitignore` verification happened independently before committing and pushing.
