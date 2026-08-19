## Why

Four small usability issues need fixing:

1. **Settings page options have no horizontal padding** — The dropdown and whitelist tile sit flush against the edges within the ScrollView content, looking cramped. The outer LinearLayout has `paddingHorizontal="28dp"` but the inner ScrollView content has no additional inset padding for the option content.

2. **Whitelist picker dialog has no search bar** — When the user has 100+ apps installed, scrolling through the entire alphabetical list to find the app they want to whitelist is tedious. A search/filter bar at the top of the dialog would make finding apps instant.

3. **App drawer keyboard doesn't auto-focus** — When the user swipes to the App Drawer screen, the search bar is visible but not focused. The user has to manually tap it to start typing. Since the primary action on this screen is searching for an app, the keyboard should auto-pop on entry.

4. **Overlay permission not requested on first launch** — The `SYSTEM_ALERT_WINDOW` permission for the floating timer overlay is only requested when the user first triggers a `TIMED_UNLOCK` state, which interrupts the unproductive session flow. It should be requested proactively during first launch, right after the home launcher permission dialog.

## What Changes

- Add horizontal padding to the settings page inner content or adjust the ScrollView content area margins
- Add a search `EditText` to `dialog_whitelist_picker.xml` above the RecyclerView, with filter logic in `WhitelistPickerDialog.kt`
- In `AppDrawerFragment`, request focus on `etSearch` and show the soft keyboard when the fragment becomes visible (via `setMenuVisibility` or a ViewPager2 page change callback)
- In `LauncherActivity.onCreate()`, request overlay permission right after the home launcher dialog if `!Settings.canDrawOverlays(this)`

## Capabilities

### Modified Capabilities

- `settings`: Better visual padding and search in whitelist picker
- `app-drawer`: Auto-focus search bar with keyboard on screen entry
- `launcher-shell`: Overlay permission requested proactively on first launch

## Impact

- **Modified files**: `activity_settings.xml` (padding), `dialog_whitelist_picker.xml` (add search EditText), `WhitelistPickerDialog.kt` (filter logic), `AppDrawerFragment.kt` (auto-focus + keyboard), `LauncherActivity.kt` (overlay permission on first launch)
- **No new files, no new dependencies**
