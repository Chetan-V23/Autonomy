## Why

The launcher currently has no user configuration. The timer duration is hardcoded to 10 minutes, and all apps are uniformly locked in the LOCKED state with no exceptions. Users need:

1. **Custom timer duration** — Different users have different tolerance levels for unproductive sessions. A 2-minute timer is punitive; 15 minutes might be reasonable for a quick YouTube break. The user should be able to choose from preset durations (2, 3, 5, 10, 15 minutes).

2. **App whitelist** — Essential apps like Clock (alarms), payment apps (Google Pay, PhonePe), and emergency contacts should always be accessible regardless of lock state. Without this, the launcher actively blocks critical daily functions, making it impractical as a primary launcher.

## What Changes

- Create a `SettingsActivity` with the Stitch design language, accessible via a gear icon on the Intent Entry header (replacing the current help button)
- Add a timer duration dropdown (Spinner) with preset values: 2, 3, 5, 10, 15 minutes. Store the selection in `SharedPreferences`
- Add an "Always Accessible Apps" section with a tile + plus button that opens a multi-select dialog of installed apps
- Show whitelisted apps as a horizontal scrollable list of icons below the tile
- Persist whitelisted app package names in `SharedPreferences` (as a `StringSet`)
- Update `TimerService` to read the configured duration from `SharedPreferences` instead of the hardcoded constant
- Update `AppListAdapter` to check the whitelist — whitelisted apps remain fully enabled (full opacity, clickable) even in LOCKED state

## Capabilities

### New Capabilities

- `settings`: A settings screen with timer duration configuration and app whitelist management

### Modified Capabilities

- `timer-service`: Timer duration is configurable via SharedPreferences (default: 10 minutes)
- `app-drawer`: Whitelisted apps are always enabled regardless of lock state

## Impact

- **New files**: `SettingsActivity.kt`, `activity_settings.xml`, `SettingsPreferences.kt` (SharedPreferences helper), `WhitelistPickerDialog.kt` (multi-select dialog for choosing apps), settings icon drawable
- **Modified files**: `fragment_intent_entry.xml` (replace help icon with settings gear), `IntentEntryFragment.kt` (launch SettingsActivity on gear tap), `TimerService.kt` (read duration from prefs), `AppListAdapter.kt` (whitelist check in bind), `AndroidManifest.xml` (register SettingsActivity)
- **No new dependencies**
