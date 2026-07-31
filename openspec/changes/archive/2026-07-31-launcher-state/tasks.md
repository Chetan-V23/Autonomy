## 1. Dependencies

- [x] 1.1 Add `androidx.lifecycle:lifecycle-viewmodel-ktx` and `androidx.fragment:fragment-ktx` to version catalog and `app/build.gradle.kts`

## 2. State Machine Core

- [x] 2.1 Create `LauncherState.kt` — enum with `LOCKED`, `UNLOCKED`, `TIMED_UNLOCK`
- [x] 2.2 Create `LauncherViewModel.kt` — `ViewModel` with `MutableStateFlow<LauncherState>(LOCKED)`, expose as `StateFlow`, provide `unlock()`, `timedUnlock()`, `lock()` methods

## 3. App Drawer Locked Appearance

- [x] 3.1 Update `AppListAdapter.kt` — add `setLocked(Boolean)` method, apply `alpha = 0.4f` and disable clicks when locked, `alpha = 1.0f` and enable clicks when unlocked
- [x] 3.2 Update `AppDrawerFragment.kt` — observe `LauncherViewModel.state` via `activityViewModels()`, call `adapter.setLocked()` on state changes

## 4. Intent Entry Wiring

- [x] 4.1 Update `IntentEntryFragment.kt` — on Submit with non-empty text, call `viewModel.unlock()` via `activityViewModels()`. Show error toast for empty text.

## 5. LauncherActivity State Management

- [x] 5.1 Update `LauncherActivity.kt` — initialize `LauncherViewModel`, reset to `LOCKED` in `onNewIntent()`

## 6. Emergency Unlock Gesture

- [x] 6.1 Create `EmergencyUnlockDetector.kt` — detect 5+ simultaneous fingers held for 1 second, invoke callback on success
- [x] 6.2 Attach `EmergencyUnlockDetector` in `LauncherActivity.dispatchTouchEvent()` — on trigger, call `viewModel.unlock()` and provide haptic/toast feedback

## 7. Verification

- [x] 7.1 Build with `./gradlew assembleDebug` — no errors
- [x] 7.2 Verify app drawer shows apps greyed out on fresh launch
- [x] 7.3 Verify submitting non-empty intention unlocks app drawer (full color, clickable)
- [x] 7.4 Verify submitting empty text keeps apps locked
- [x] 7.5 Verify home button press resets to locked state
- [x] 7.6 Verify 5-finger long tap unlocks apps from any screen
