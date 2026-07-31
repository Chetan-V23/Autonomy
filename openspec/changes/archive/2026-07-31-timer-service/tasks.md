## 1. Permissions & Manifest

- [x] 1.1 Add `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, `SYSTEM_ALERT_WINDOW`, and `POST_NOTIFICATIONS` permissions to `AndroidManifest.xml`
- [x] 1.2 Declare `TimerService` in `AndroidManifest.xml` as a foreground service with `foregroundServiceType="specialUse"`

## 2. Timer Service

- [x] 2.1 Create `TimerService.kt` — foreground service with `CountDownTimer` (10 minutes), posts persistent notification with remaining time, on expiry sends `startActivity` intent to `LauncherActivity` with `EXTRA_TIMER_EXPIRED`
- [x] 2.2 Create notification channel (`autonomy_timer`) in `AutonomyApplication.kt` or `TimerService.onCreate()`

## 3. Floating Overlay

- [x] 3.1 Create `timer_overlay.xml` — small pill layout with time text ("MM:SS") matching Stitch design
- [x] 3.2 Create `FloatingTimerView.kt` — manages `WindowManager.addView()` / `removeView()` with `TYPE_APPLICATION_OVERLAY`, `FLAG_NOT_FOCUSABLE`, `FLAG_NOT_TOUCH_MODAL`, positioned bottom-right
- [x] 3.3 Wire overlay into `TimerService` — add overlay on start (if `SYSTEM_ALERT_WINDOW` granted), update text every second, remove on stop

## 4. Activity Wiring

- [x] 4.1 Update `LauncherActivity.kt` — observe `LauncherViewModel.state`, start `TimerService` on `TIMED_UNLOCK`, stop on `LOCKED`/`UNLOCKED`
- [x] 4.2 Update `LauncherActivity.onNewIntent()` — check for `EXTRA_TIMER_EXPIRED` extra, reset state to `LOCKED`
- [x] 4.3 Add `SYSTEM_ALERT_WINDOW` permission check — if not granted when timer starts, open `Settings.ACTION_MANAGE_OVERLAY_PERMISSION`

## 5. POST_NOTIFICATIONS Runtime Permission

- [x] 5.1 Request `POST_NOTIFICATIONS` permission on Android 13+ (API 33) at timer start if not already granted

## 6. Verification

- [x] 6.1 Build with `./gradlew assembleDebug` — no errors
- [ ] 6.2 Verify submitting unproductive intent starts timer service and shows floating overlay
- [ ] 6.3 Verify overlay shows countdown updating every second
- [ ] 6.4 Verify timer expiry brings user back to Intent Entry in LOCKED state
- [ ] 6.5 Verify pressing home button stops timer and removes overlay
- [ ] 6.6 Verify overlay does not block touch events on underlying apps
- [ ] 6.7 Verify notification shows remaining time while timer is active
