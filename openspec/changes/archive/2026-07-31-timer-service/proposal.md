## Why

When the classifier returns `UNPRODUCTIVE`, the launcher transitions to `TIMED_UNLOCK` — but currently nothing actually happens differently from `UNLOCKED`. The core Autonomy feature is a 10-minute global countdown timer that runs across all apps and, on expiry, returns the user to the launcher's Intent Entry screen in `LOCKED` state. This requires a foreground service (to survive app switches) and a floating overlay (SYSTEM_ALERT_WINDOW) so the user always sees the remaining time.

## What Changes

- Create `TimerService` — a foreground service that counts down from 10 minutes, broadcasting remaining time via `LocalBroadcastManager` or a bound service interface
- Create a floating timer overlay — a small pill/badge (bottom-right of screen) showing remaining time (e.g., "09:42"), visible over all apps via `SYSTEM_ALERT_WINDOW`
- On timer expiry: bring `LauncherActivity` to the foreground, reset state to `LOCKED`, navigate to Intent Entry screen
- Wire the `TIMED_UNLOCK` state transition to start the timer service
- Wire the `LOCKED` state transition (home button, timer expiry) to stop the timer service and remove the overlay
- Add `FOREGROUND_SERVICE` and `SYSTEM_ALERT_WINDOW` permissions to manifest
- Add `POST_NOTIFICATIONS` permission for Android 13+ foreground service notification

## Capabilities

### New Capabilities

- `timer-service`: A foreground countdown timer service with floating overlay that enforces the 10-minute unproductive usage limit

### Modified Capabilities

- `launcher-state`: `TIMED_UNLOCK` now starts the timer service; `LOCKED` now stops it. Timer expiry triggers return-to-home and lock.

## Impact

- **New files**: `TimerService.kt` (foreground service with countdown), `FloatingTimerView.kt` (overlay window manager view), `timer_overlay.xml` (overlay layout)
- **Modified files**: `LauncherActivity.kt` (observe state to start/stop timer, handle timer expiry intent), `LauncherViewModel.kt` (may expose timer-related state), `AndroidManifest.xml` (permissions + service declaration)
- **Permissions**: `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, `SYSTEM_ALERT_WINDOW`, `POST_NOTIFICATIONS`
