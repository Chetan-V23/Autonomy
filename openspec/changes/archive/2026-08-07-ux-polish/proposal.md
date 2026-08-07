## Why

Three usability issues degrade the daily experience of using Autonomy as a primary launcher:

1. **App drawer search text persists after launching an app** — The filter EditText retains its text when the user returns from a launched app, showing a filtered list instead of all apps. The user expects a clean app drawer every time.

2. **UI content overlaps the status bar** — All three fragment layouts (Intent Entry, App Drawer, Stats) use a flat `20dp` padding that doesn't account for the system status bar height. The "Autonomy" header and other top elements are partially hidden behind the notification bar.

3. **Default home launcher dialog doesn't appear** — The `RoleManager.createRequestRoleIntent()` result is launched with `startActivity()` instead of the Activity Result API, which silently fails to show the role selection dialog on modern Android.

## What Changes

- Clear the app drawer search `EditText` when a user launches an app, and also on `onResume()` to handle all return paths
- Apply proper status bar insets to all three fragment layouts using `ViewCompat.setOnApplyWindowInsetsListener` to add dynamic top padding equal to the status bar height
- Fix the default launcher request by switching from `startActivity()` to `registerForActivityResult()` with `ActivityResultContracts.StartActivityForResult`

## Capabilities

### Modified Capabilities

- `app-drawer`: Search text is cleared when launching an app and on resume
- `screen-pager`: All three fragment layouts respect system window insets (status bar)
- `launcher-shell`: Default home launcher request uses the Activity Result API correctly

## Impact

- **Modified files**: `AppDrawerFragment.kt` (clear search on launch + onResume), `fragment_intent_entry.xml` (status bar aware padding), `fragment_app_drawer.xml` (status bar aware padding), `fragment_stats.xml` (status bar aware padding), `LauncherActivity.kt` (Activity Result API for RoleManager), plus all three fragments' `onViewCreated` for inset handling
- **No new dependencies**
