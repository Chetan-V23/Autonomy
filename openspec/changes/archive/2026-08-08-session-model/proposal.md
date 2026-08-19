## Why

The current session model has a critical usability flaw: pressing the home button always locks the apps, regardless of whether the user is in a productive or unproductive session. This means users cannot multitask between apps — every time they press home they're forced back to the intent entry screen in LOCKED state. The home button is the #1 way users navigate between apps, so this makes the launcher hostile to normal phone use.

The correct model: **only two things should lock the apps:**
1. The user physically locking their phone (screen off via power button or timeout)
2. The unproductive mode timer expiring

Pressing the home button should navigate to the launcher but preserve the current session state. The user can freely switch between apps by going home → app drawer → launch another app — as long as they haven't locked their phone.

## What Changes

- Remove the unconditional `viewModel.lock()` from `onNewIntent` — home button presses no longer lock
- `onNewIntent` only locks when the timer-expired extra is present
- Register a `BroadcastReceiver` for `ACTION_SCREEN_OFF` in `LauncherActivity` — this is the new lock trigger
- The `ACTION_SCREEN_OFF` receiver calls `viewModel.lock()` and navigates to the intent entry screen
- Timer expiry continues to lock via the existing intent extra mechanism

## Capabilities

### Modified Capabilities

- `launcher-state`: Lock is triggered by screen-off and timer expiry only, not by home button press

## Impact

- **Modified files**: `LauncherActivity.kt` (rewrite `onNewIntent` to only lock on timer expiry, register/unregister `ACTION_SCREEN_OFF` receiver, add screen-off handling)
- **No new files, no new dependencies, no new permissions**
