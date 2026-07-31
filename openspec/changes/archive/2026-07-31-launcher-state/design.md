## Context

The Autonomy launcher has three screens (Stats, Intent Entry, App Drawer) and a functional app drawer that lists all installed apps. Currently, apps are always clickable. The core product requirement is that apps start locked on every screen activation, and only unlock after the user submits a valid intention. This change introduces the state machine that governs this behavior.

The LLM classifier does not exist yet (Change 5). In this change, any non-empty submission transitions to `UNLOCKED`. The classifier will later determine whether the unlock is `UNLOCKED` (productive) or `TIMED_UNLOCK` (unproductive).

## Goals / Non-Goals

**Goals:**
- Introduce `LauncherState` enum with `LOCKED`, `UNLOCKED`, `TIMED_UNLOCK` states
- Share state across fragments via `LauncherViewModel` using `StateFlow`
- App drawer greys out and disables app taps when `LOCKED`
- App drawer restores full color and enables taps when `UNLOCKED` or `TIMED_UNLOCK`
- Intent entry "Submit" with non-empty text transitions state to `UNLOCKED`
- `onNewIntent` (home button press) resets state to `LOCKED`
- 5-finger long tap anywhere on the launcher bypasses lock → transitions to `UNLOCKED`

**Non-Goals:**
- LLM classification of intents — Change 5
- Timer countdown for `TIMED_UNLOCK` — Change 6
- Distinguishing `UNLOCKED` vs `TIMED_UNLOCK` in this change — both are treated as "apps are accessible" for now
- Blocking swipe to app drawer when locked — user can swipe there, but apps are greyed/disabled
- Stats screen changes — no state awareness needed yet

## Decisions

### D1: LauncherState as enum

**Decision**: Use a simple enum `LauncherState { LOCKED, UNLOCKED, TIMED_UNLOCK }` rather than a sealed class.

**Rationale**: The state has no associated data in this change. `TIMED_UNLOCK` will eventually carry a timer reference (Change 6), but for now, all three states are data-free. An enum is simpler. If/when `TIMED_UNLOCK` needs data, we can migrate to a sealed class — a low-cost refactor.

**Alternatives considered**: Sealed class hierarchy with data — premature complexity for this change.

### D2: LauncherViewModel with StateFlow

**Decision**: Create a `LauncherViewModel` holding a `MutableStateFlow<LauncherState>` exposed as `StateFlow<LauncherState>`. Fragments access it via `activityViewModels()`.

**Rationale**: `StateFlow` is lifecycle-aware when collected with `repeatOnLifecycle`. The ViewModel survives configuration changes and is scoped to the activity, making it the natural place for state shared across all three fragments. Both `AppDrawerFragment` and `IntentEntryFragment` need to read/write the state.

### D3: Greyed-out app items when locked

**Decision**: In `AppListAdapter`, apply `alpha = 0.4f` to the entire item view and set `isClickable = false` when locked. Restore `alpha = 1.0f` and `isClickable = true` when unlocked.

**Rationale**: The Stitch design specifies "greyed out, unclickable" for locked apps (Decision #17). Using alpha is visually clean and works with any app icon. The adapter receives a `locked: Boolean` that controls the visual state, and the fragment calls `setLocked(boolean)` + re-submits the list to trigger a rebind.

### D4: EmergencyUnlockDetector as a custom TouchListener

**Decision**: Create an `EmergencyUnlockDetector` that implements `View.OnTouchListener` and detects when 5+ fingers are touching simultaneously for 1 second (long press). Attach it to the ViewPager2's parent view in `LauncherActivity`.

**Rationale**: Standard `GestureDetector` doesn't handle multi-finger long press. A custom touch listener tracking `ACTION_POINTER_DOWN` / `ACTION_POINTER_UP` events with a `Handler.postDelayed` for the 1-second hold is straightforward. Attaching to the activity's content view ensures it works on any screen.

### D5: Submit transitions to UNLOCKED (temporary)

**Decision**: When the user presses Submit with non-empty text, set `LauncherState` to `UNLOCKED`. When the LLM classifier arrives (Change 5), this will be replaced with the classifier's result determining `UNLOCKED` vs `TIMED_UNLOCK` vs staying `LOCKED`.

**Rationale**: This makes the state machine testable and demonstrable without the LLM. The transition point is isolated in `IntentEntryFragment`, making it easy to replace later.

## Risks / Trade-offs

- **Risk**: ViewPager2 may intercept touch events before the 5-finger detector sees them → **Mitigation**: Attach the detector to the decor view or use `dispatchTouchEvent()` override in `LauncherActivity` to inspect touches before they reach the view hierarchy
- **Risk**: `TIMED_UNLOCK` is defined but functionally identical to `UNLOCKED` until Change 6 → **Mitigation**: Acceptable — it establishes the enum contract for future changes. No code paths distinguish them yet.
- **Trade-off**: Adapter rebind for locked/unlocked is a full list refresh → acceptable for lists of ~100 items; `DiffUtil` minimizes actual re-draws since only `alpha` and click-ability change
