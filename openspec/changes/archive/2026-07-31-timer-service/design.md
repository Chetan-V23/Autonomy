## Context

The launcher has a state machine with `LOCKED`, `UNLOCKED`, and `TIMED_UNLOCK`. The classifier (Change 5) sets `TIMED_UNLOCK` for unproductive intents, but nothing currently enforces the time limit. The Stitch mockup shows a floating timer pill (bottom-right, "10:00" with "SYSTEM" badge) that persists over all apps.

The timer is global — it counts down regardless of which app the user is in. On expiry, the user is returned to the launcher's Intent Entry screen and the state resets to `LOCKED`. The overlay requires `SYSTEM_ALERT_WINDOW` permission (Decision #27: requested at first launch onboarding — that onboarding flow is Change 9, but the permission check/request can be added here).

## Goals / Non-Goals

**Goals:**
- Foreground service with a 10-minute countdown timer
- Floating overlay pill showing remaining time, visible over all apps
- On expiry: bring launcher to foreground, reset to `LOCKED`, navigate to Intent Entry
- Start timer when state enters `TIMED_UNLOCK`
- Stop timer and remove overlay when state returns to `LOCKED`
- Notification for foreground service (required by Android)
- Request `SYSTEM_ALERT_WINDOW` permission if not granted (via `Settings.ACTION_MANAGE_OVERLAY_PERMISSION`)

**Non-Goals:**
- Onboarding flow for permission request — Change 9
- Pausing/resuming the timer — always counts down
- Customizable timer duration — hardcoded 10 minutes for V1
- Timer persistence across process death — if the process dies, the timer resets (acceptable for V1)

## Decisions

### D1: Foreground service with CountDownTimer

**Decision**: Use a started foreground service (`TimerService`) with Android's `CountDownTimer` for the 10-minute countdown. The service posts a persistent notification showing remaining time.

**Rationale**: A foreground service survives app switches and is the standard Android pattern for ongoing background work. `CountDownTimer` is simple and sufficient for a fixed-duration countdown. The notification is required by Android for foreground services and doubles as a useful display of remaining time.

**Alternatives considered**: `AlarmManager` — overkill for a countdown, and exact alarms require additional permissions on Android 12+. `Handler.postDelayed` loop — works but `CountDownTimer` is cleaner.

### D2: Floating overlay via WindowManager

**Decision**: Add the timer overlay as a system window (`TYPE_APPLICATION_OVERLAY`) via `WindowManager` from the service. The overlay is a small rounded pill showing "MM:SS" text, positioned at the bottom-right corner.

**Rationale**: `SYSTEM_ALERT_WINDOW` + `TYPE_APPLICATION_OVERLAY` is the standard pattern for overlays that persist across activities. The service manages the overlay lifecycle (add on start, update every second, remove on stop). This matches the Stitch design showing the timer floating over all screens.

### D3: Service-to-Activity communication via Intent

**Decision**: On timer expiry, the service sends a `startActivity` intent to `LauncherActivity` with an extra (`EXTRA_TIMER_EXPIRED = true`). The activity checks this in `onNewIntent` and resets state to `LOCKED`.

**Rationale**: Simple and reliable. The launcher activity already handles `onNewIntent` for home-button resets. Adding a check for the timer-expired extra is minimal. No need for broadcast receivers or bound service complexity.

**Alternatives considered**: `LocalBroadcastManager` — deprecated. `LiveData`/`StateFlow` shared between service and activity — services don't naturally share ViewModels with activities; an intent is simpler.

### D4: Start/stop timer from LauncherActivity state observation

**Decision**: `LauncherActivity` observes `LauncherViewModel.state` and starts `TimerService` when state becomes `TIMED_UNLOCK`, stops it when state becomes `LOCKED` or `UNLOCKED`.

**Rationale**: The activity is the natural coordinator between the ViewModel (state) and the service (system resource). The state observation is already in place for the app drawer; adding service start/stop is a clean extension.

### D5: Permission check inline, not onboarding

**Decision**: When the timer needs to start and `SYSTEM_ALERT_WINDOW` is not granted, prompt the user via `Settings.ACTION_MANAGE_OVERLAY_PERMISSION`. The timer still runs (with notification) but the overlay is not shown until permission is granted.

**Rationale**: The full onboarding flow is in Change 9. For now, a just-in-time permission request is sufficient. The timer functionality works regardless of the overlay — the user still sees the countdown in the notification. The overlay is a nice-to-have until the permission is granted.

## Risks / Trade-offs

- **Risk**: Android 13+ requires `POST_NOTIFICATIONS` runtime permission for the foreground service notification to be visible → **Mitigation**: Request the permission; the service can still run even if the notification is silently hidden.
- **Risk**: Some OEMs aggressively kill foreground services → **Mitigation**: Acceptable for V1 on Pixel (target device). The `START_STICKY` flag helps with restart.
- **Risk**: Overlay may be behind the keyboard or conflict with other system UI → **Mitigation**: Position at bottom-right with appropriate `FLAG_NOT_FOCUSABLE` and `FLAG_NOT_TOUCH_MODAL` flags so it doesn't interfere with touch events.
- **Trade-off**: Timer does not persist across process death → acceptable for V1; a restarted timer is better than a complex serialization mechanism.
