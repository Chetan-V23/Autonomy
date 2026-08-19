## 1. Screen-Off Receiver

- [x] 1.1 Add a `BroadcastReceiver` field (`screenOffReceiver`) in `LauncherActivity` that listens for `Intent.ACTION_SCREEN_OFF` and calls `viewModel.lock()`
- [x] 1.2 Register the receiver in `onCreate()` with `IntentFilter(Intent.ACTION_SCREEN_OFF)` via `registerReceiver()`
- [x] 1.3 Unregister the receiver in `onDestroy()` via `unregisterReceiver()`

## 2. Fix onNewIntent

- [x] 2.1 Update `onNewIntent()` — only call `viewModel.lock()` when `EXTRA_TIMER_EXPIRED` is `true`. Remove the unconditional `viewModel.lock()` call.
- [x] 2.2 Keep the ViewPager reset to index 1 on all `onNewIntent` calls (home press and timer expiry both navigate to intent entry)

## 3. Verification

- [x] 3.1 Build with `./gradlew assembleDebug` — no errors
- [x] 3.2 Verify: Submit productive intent → launch app → press home → apps remain unlocked in drawer
- [x] 3.3 Verify: Submit productive intent → launch app → lock phone screen → unlock phone → apps are locked, intent entry shown
- [x] 3.4 Verify: Submit unproductive intent → timer starts → lock phone screen → timer stops, apps locked
- [x] 3.5 Verify: Submit unproductive intent → timer expires → apps locked, returns to intent entry
- [x] 3.6 Verify: In LOCKED state → home press → stays locked (no change)
