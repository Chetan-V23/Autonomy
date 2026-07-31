## Why

The launcher currently shows all apps as always clickable — there is no concept of "locked" or "unlocked." The core Autonomy philosophy requires that apps start locked, and only become accessible after the user declares a valid intention. Without a state machine, the intent entry screen has no effect on app accessibility. Additionally, the user needs an emergency escape hatch (5-finger long tap) to bypass the lock in urgent situations.

## What Changes

- Introduce a `LauncherState` enum (`LOCKED`, `UNLOCKED`, `TIMED_UNLOCK`) that governs app drawer behavior
- Launcher starts in `LOCKED` state on every fresh launch / home return
- In `LOCKED` state: app drawer shows apps greyed out and unclickable
- In `UNLOCKED` / `TIMED_UNLOCK` state: app drawer shows apps in full color and clickable
- Wire the intent entry "Submit" button to transition from `LOCKED` → `UNLOCKED` (for now — real classification comes in Change 5)
- Implement 5-finger long tap gesture detector as a global emergency unlock bypass
- `LauncherState` is held in a `LauncherViewModel` shared across all fragments via `activityViewModels()`

## Capabilities

### New Capabilities

- `launcher-state`: The locked/unlocked state machine that controls app accessibility, visual state of the app drawer, and the 5-finger emergency bypass gesture

### Modified Capabilities

- `app-drawer`: The app drawer now responds to launcher state — items are greyed out and unclickable when locked, full color and clickable when unlocked

## Impact

- **New files**: `LauncherState.kt` (enum), `LauncherViewModel.kt` (shared ViewModel with `StateFlow<LauncherState>`), `EmergencyUnlockDetector.kt` (5-finger gesture detector)
- **Modified files**: `AppDrawerFragment.kt` (observe state, toggle locked/unlocked visuals), `AppListAdapter.kt` (support locked appearance — greyed icons, disabled clicks), `IntentEntryFragment.kt` (submit transitions to UNLOCKED), `LauncherActivity.kt` (attach gesture detector, initialize ViewModel, reset to LOCKED on `onNewIntent`)
- **Dependencies**: `androidx.lifecycle:lifecycle-viewmodel-ktx` and `androidx.fragment:fragment-ktx` for `activityViewModels()` and `StateFlow`
