## Context

The Intent Entry screen has a header with the Autonomy icon/name on the left and a help button (`btnHelp`, `?` icon) on the right. The settings gear replaces this help button. The timer duration is hardcoded as `TIMER_DURATION_MS = 10 * 60 * 1000L` in `TimerService`. The `AppListAdapter.bind()` uses a single `isLocked` boolean to grey out and disable all apps uniformly.

## Goals / Non-Goals

**Goals:**
- Settings screen with Stitch design language (surface_dim background, primary accents)
- Timer duration dropdown: 2, 3, 5, 10, 15 minutes — persisted in SharedPreferences
- App whitelist section: tile with "+" button to add apps, horizontal scrollable icon list below
- Multi-select dialog to pick apps for the whitelist
- Whitelisted apps always enabled in the app drawer (full opacity, clickable, even when LOCKED)
- Replace `btnHelp` (?) icon with a settings gear icon that launches `SettingsActivity`

**Non-Goals:**
- Theme/appearance settings — future work
- Notification settings — handled by Android system
- Data export/import — future work
- Wallpaper picker — separate change
- About/version page — can be added later

## Decisions

### D1: SharedPreferences for settings persistence

**Decision**: Create a `SettingsPreferences` singleton that wraps `SharedPreferences` with typed getters/setters: `getTimerDurationMinutes(): Int`, `setTimerDurationMinutes(Int)`, `getWhitelistedPackages(): Set<String>`, `setWhitelistedPackages(Set<String>)`.

**Rationale**: SharedPreferences is the simplest persistence for key-value settings. Room would be overkill for two settings. The singleton is accessible from `TimerService`, `AppListAdapter`, and `SettingsActivity` without dependency injection.

### D2: Timer duration as Spinner dropdown

**Decision**: Use a Material `Spinner` (or `MaterialAutoCompleteTextView` with `ArrayAdapter` for a dropdown style) showing values "2 min", "3 min", "5 min", "10 min", "15 min". The selected value maps to minutes stored as an Int in SharedPreferences. Default: 10 min.

**Rationale**: A dropdown is the simplest interaction for a small fixed set of options. The values are displayed as human-readable strings ("5 min") but stored as the integer minutes value.

### D3: App whitelist — tile with plus button + horizontal icon list

**Decision**: The whitelist section has:
1. A section header: "Always Accessible Apps"
2. A tile (card-like) with the text "Add apps to whitelist" and a "+" icon on the right side. Tapping it opens a multi-select dialog.
3. Below the tile: a `HorizontalScrollView` containing a `LinearLayout` of app icons (48dp each) for currently whitelisted apps. If no apps are whitelisted, show nothing.

**Rationale**: Matches the user's described UI. The horizontal scrollable list gives a quick visual summary of whitelisted apps. The "+" tile is the clear action point.

### D4: Multi-select dialog for whitelist picker

**Decision**: Use a `DialogFragment` or `AlertDialog` with a multi-choice list of installed apps (label + icon). Pre-select already whitelisted apps. On "Done", save the updated set to SharedPreferences.

**Rationale**: A dialog keeps the user in context of the settings page. Multi-select allows adding/removing multiple apps at once. Using the existing `AppRepository` to load the app list ensures consistency with the app drawer.

### D5: Whitelist enforcement in AppListAdapter

**Decision**: Add a `whitelistedPackages: Set<String>` field to `AppListAdapter`. In `bind()`, if `isLocked` is true but the app's `componentName.packageName` is in the whitelist set, treat it as unlocked (full alpha, clickable).

**Rationale**: Minimal change to the adapter. The whitelist check is a simple `Set.contains()` lookup — O(1). The adapter already receives `isLocked` state; we just add an exception path.

### D6: TimerService reads duration from SharedPreferences

**Decision**: In `TimerService.startTimer()`, read `SettingsPreferences.getTimerDurationMinutes()` and convert to milliseconds. Replace the hardcoded `TIMER_DURATION_MS` constant usage with this dynamic value.

**Rationale**: The service already runs in the app process, so SharedPreferences is accessible. The value is read once at timer start — no need to observe changes mid-countdown.

### D7: Settings entry point — replace help button

**Decision**: In `fragment_intent_entry.xml`, change `btnHelp` icon from `ic_menu_help` to a settings gear (`ic_settings` vector drawable). In `IntentEntryFragment`, the click listener launches `SettingsActivity` via `startActivity(Intent(...))`.

**Rationale**: The help button has no current functionality beyond the icon. The settings gear is universally understood. The Intent Entry screen is the default home screen, so the gear is always accessible.

## Risks / Trade-offs

- **Risk**: SharedPreferences `StringSet` is not ordered — the horizontal icon list order may vary → **Mitigation**: Sort whitelisted apps alphabetically, consistent with the app drawer.
- **Risk**: Whitelist stored by package name — if app is uninstalled and reinstalled, it stays whitelisted (desired behavior). But if package name changes (rare), it silently drops out → **Mitigation**: Acceptable edge case.
- **Trade-off**: No undo/confirmation on whitelist changes — changes are immediate → acceptable for V1, the user can always re-open and modify.
