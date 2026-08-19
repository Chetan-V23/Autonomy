## Context

`LauncherActivity` uses `singleTask` launch mode. When the user presses the home button, Android calls `onNewIntent` on the existing instance. Currently, `onNewIntent` unconditionally calls `viewModel.lock()` and resets the pager to index 1 (intent entry). This means every home press = lock.

The timer expiry path also goes through `onNewIntent` — `TimerService.onTimerExpired()` sends an intent with `EXTRA_TIMER_EXPIRED = true`. This extra needs to continue triggering a lock.

`ACTION_SCREEN_OFF` is a broadcast that fires when the screen turns off (power button, timeout, etc.). It can only be registered dynamically (not in the manifest). It fires even when the app is in the background.

## Goals / Non-Goals

**Goals:**
- Home button press (`onNewIntent` without timer extra) → navigate to intent entry page but do NOT change state
- Screen off (`ACTION_SCREEN_OFF`) → lock apps (`viewModel.lock()`)
- Timer expiry (`onNewIntent` with `EXTRA_TIMER_EXPIRED`) → lock apps (existing behavior preserved)
- ViewPager resets to intent entry (index 1) on both lock triggers and on home press

**Non-Goals:**
- Handling `ACTION_SCREEN_ON` / `ACTION_USER_PRESENT` — not needed, the lock happens on screen-off
- Persisting lock state across process death — the ViewModel already defaults to LOCKED on creation
- Changing the timer service behavior — timer expiry path is unchanged

## Decisions

### D1: Conditional lock in onNewIntent

**Decision**: In `onNewIntent`, only call `viewModel.lock()` if the intent has `EXTRA_TIMER_EXPIRED = true`. Otherwise, just navigate to the intent entry page (set ViewPager to index 1) without changing state.

```
onNewIntent(intent):
  if intent has EXTRA_TIMER_EXPIRED:
    viewModel.lock()
  // Always navigate to home page
  viewPager.setCurrentItem(1, false)
```

**Rationale**: The home button is the most common way to return to the launcher. Users need to multitask — open app A, go home, open app B — without being forced to re-enter an intention each time. Only the timer expiry should lock via this path.

### D2: ACTION_SCREEN_OFF BroadcastReceiver

**Decision**: Register a `BroadcastReceiver` for `Intent.ACTION_SCREEN_OFF` in `LauncherActivity.onCreate()` and unregister in `onDestroy()`. When received, call `viewModel.lock()`.

```kotlin
private val screenOffReceiver = object : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_SCREEN_OFF) {
            viewModel.lock()
        }
    }
}
```

**Rationale**: `ACTION_SCREEN_OFF` is the exact system event that corresponds to "user locked their phone." It fires on power button press and screen timeout. Registering dynamically is required (ACTION_SCREEN_OFF cannot be declared in the manifest). The receiver lifetime matches the activity lifetime — since it's `singleTask`, the activity lives as long as the launcher is running.

### D3: ViewPager reset on all return-to-home paths

**Decision**: Always reset the ViewPager to index 1 in `onNewIntent`, regardless of lock state. This ensures the user always lands on the intent entry screen when pressing home.

**Rationale**: Even if the user is in an active session (UNLOCKED/TIMED_UNLOCK), the intent entry screen is the logical "home" of the launcher. The user can still swipe to the app drawer from there. If they're unlocked, the apps are immediately accessible.

### D4: Timer service interaction with screen-off

**Decision**: When the screen is locked during a `TIMED_UNLOCK` session:
- `ACTION_SCREEN_OFF` fires → `viewModel.lock()` → state becomes `LOCKED`
- The state observer in `handleStateChange` sees `LOCKED` → stops the `TimerService`
- Timer is cancelled; the unproductive session ends early

**Rationale**: Locking the phone is the user's signal that they're done with the phone. Continuing a timer while the screen is off is pointless — the user isn't using apps. When they unlock, they start fresh with a new intention prompt.

## Risks / Trade-offs

- **Risk**: `ACTION_SCREEN_OFF` fires even during incoming calls or accidental power button presses → **Mitigation**: This is acceptable — a brief re-entry of intention is a minor friction vs. the alternative of apps staying unlocked indefinitely. The 5-finger emergency escape is always available.
- **Risk**: If the activity is destroyed by the system while in background, the receiver is lost → **Mitigation**: ViewModel defaults to `LOCKED` on creation, so if the activity is recreated, it starts locked anyway. This is safe-by-default.
- **Trade-off**: Timed session timer stops on screen lock (user loses remaining time) → acceptable per user's specification that phone lock = hard stop.
