## 1. Settings Preferences Helper

- [x] 1.1 Create `SettingsPreferences.kt` — singleton wrapping `SharedPreferences` with: `getTimerDurationMinutes(): Int` (default 10), `setTimerDurationMinutes(Int)`, `getWhitelistedPackages(): Set<String>`, `setWhitelistedPackages(Set<String>)`. Initialize from `AutonomyApplication.instance`.

## 2. Settings Activity UI

- [x] 2.1 Create settings gear icon drawable `ic_settings.xml` (vector, 24dp, using on_surface color)
- [x] 2.2 Create `activity_settings.xml` — Stitch design language layout with:
  - Back arrow + "Settings" title header
  - "Timer Duration" section label + Spinner/dropdown with options "2 min", "3 min", "5 min", "10 min", "15 min"
  - "Always Accessible Apps" section label
  - Tile card with "Add apps to whitelist" text + "+" icon (right-aligned), clickable
  - HorizontalScrollView below the tile for whitelisted app icons (48dp each)
- [x] 2.3 Create `SettingsActivity.kt` — inflate layout, wire Spinner to `SettingsPreferences`, wire "+" tile to open whitelist picker dialog, populate horizontal icon list from current whitelist
- [x] 2.4 Register `SettingsActivity` in `AndroidManifest.xml`

## 3. Whitelist Picker Dialog

- [x] 3.1 Create `WhitelistPickerDialog.kt` — `DialogFragment` with multi-choice list of installed apps (icon + label), pre-selects already whitelisted apps, "Done" button saves to `SettingsPreferences`
- [x] 3.2 On dialog dismiss, refresh the horizontal icon list in `SettingsActivity`

## 4. Entry Point — Replace Help Button

- [x] 4.1 Update `fragment_intent_entry.xml` — change `btnHelp` icon from `ic_menu_help` to `@drawable/ic_settings`, update contentDescription to "Settings"
- [x] 4.2 Update `IntentEntryFragment.kt` — set `btnHelp` click listener to launch `SettingsActivity` via `startActivity(Intent(...))`

## 5. Timer Duration Integration

- [x] 5.1 Update `TimerService.kt` — in `startTimer()`, read duration from `SettingsPreferences.getTimerDurationMinutes()` and convert to millis. Replace usage of the hardcoded `TIMER_DURATION_MS` constant with the dynamic value.

## 6. Whitelist Enforcement in App Drawer

- [x] 6.1 Update `AppListAdapter.kt` — add `whitelistedPackages: Set<String>` field with a setter. In `bind()`, if `isLocked && packageName in whitelist` → treat as unlocked (alpha 1.0, clickable)
- [x] 6.2 Update `AppDrawerFragment.kt` — on `onResume()`, read whitelist from `SettingsPreferences` and pass to adapter via the new setter

## 7. Verification

- [x] 7.1 Build with `./gradlew assembleDebug` — no errors
- [x] 7.2 Verify gear icon opens Settings from Intent Entry screen
- [x] 7.3 Verify timer dropdown persists selection and new timer uses chosen duration
- [x] 7.4 Verify whitelist picker shows installed apps, pre-selects existing whitelist
- [x] 7.5 Verify whitelisted apps display as horizontal icon list in Settings
- [x] 7.6 Verify whitelisted apps are enabled (full opacity, clickable) in locked state
- [x] 7.7 Verify non-whitelisted apps remain greyed out in locked state
