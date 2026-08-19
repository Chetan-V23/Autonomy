## 1. Settings Page Padding Fix

- [x] 1.1 Update `activity_settings.xml` — add `android:paddingHorizontal="4dp"` to the inner LinearLayout inside the ScrollView to give content additional breathing room

## 2. Whitelist Picker Search Bar

- [x] 2.1 Update `dialog_whitelist_picker.xml` — add an `EditText` with `inputType="textFilter|textNoSuggestions"`, `hint="Search apps..."`, background `@drawable/bg_input_field`, between the title and RecyclerView
- [x] 2.2 Update `WhitelistPickerDialog.kt` — store the full `apps` list as a field. Add a `TextWatcher` on the search EditText that filters the adapter's displayed list by label. The `WhitelistAdapter` needs an `updateList(filteredApps)` method (or refactor to `ListAdapter`). Selection state in `currentSelected` must be preserved across filter changes.

## 3. App Drawer Keyboard Auto-Focus

- [x] 3.1 Update `AppDrawerFragment.kt` — override `setMenuVisibility(isMenuVisible: Boolean)`. When `true`: request focus on `etSearch` and show soft keyboard via `InputMethodManager.showSoftInput()`. When `false`: hide keyboard via `InputMethodManager.hideSoftInputFromWindow()`.
- [x] 3.2 Store `etSearch` as a class field (currently only accessed via `view.findViewById` in local scopes) so `setMenuVisibility` can access it

## 4. Overlay Permission on First Launch

- [x] 4.1 Update `LauncherActivity.onCreate()` — after the home launcher request block (`if (!isMyselfDefaultLauncher())`), add: if `!Settings.canDrawOverlays(this)`, launch `Settings.ACTION_MANAGE_OVERLAY_PERMISSION` with the app's package URI
- [x] 4.2 Remove the duplicate overlay permission check from `handleStateChange()` in the `TIMED_UNLOCK` branch (it's now handled at startup)

## 5. Verification

- [x] 5.1 Build with `./gradlew assembleDebug` — no errors
- [x] 5.2 Verify settings page options have adequate padding
- [x] 5.3 Verify whitelist picker dialog has a working search bar that filters apps
- [x] 5.4 Verify swiping to app drawer auto-focuses search and shows keyboard
- [x] 5.5 Verify swiping away from app drawer hides keyboard
- [x] 5.6 Verify overlay permission is requested on first launch after home launcher dialog
