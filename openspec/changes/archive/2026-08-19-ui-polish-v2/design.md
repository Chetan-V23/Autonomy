## Context

The settings page (`activity_settings.xml`) has `paddingHorizontal="28dp"` on the root LinearLayout, but the ScrollView content fills the full width. The inner content sections (timer dropdown, whitelist tile) need visual padding review.

The whitelist picker dialog (`dialog_whitelist_picker.xml`) has a RecyclerView showing all installed apps with checkboxes. No search/filter capability exists — the full list is ~100-200 items.

The app drawer fragment has an `etSearch` EditText that requires manual tap to focus. ViewPager2 keeps fragments alive (`RESUMED` state) but doesn't auto-focus inputs on page changes.

`LauncherActivity.onCreate()` requests the home launcher role via `roleLauncher`, but overlay permission is only checked in `handleStateChange()` when `TIMED_UNLOCK` is first triggered.

## Goals / Non-Goals

**Goals:**
- Fix settings page content padding so options aren't flush
- Add a search EditText to the whitelist picker dialog with real-time filtering
- Auto-focus the app drawer search and show keyboard when swiping to that page
- Request overlay permission on first launch after the home launcher dialog

**Non-Goals:**
- Redesigning the settings page layout — just padding fix
- Adding search to the main app drawer — it already has one
- Changing when the home launcher dialog appears — just adding overlay after it

## Decisions

### D1: Settings page padding fix

**Decision**: The issue is within the ScrollView — the inner content LinearLayout should have some padding or margin for visual breathing room. Looking at the current layout: the root already has `paddingHorizontal="28dp"`, so the Spinner and tiles should be properly inset. If they appear flush, it may be due to the Spinner's internal negative padding. Add `android:paddingHorizontal="4dp"` to the inner content LinearLayout within the ScrollView to give a slight additional inset.

### D2: Whitelist picker search bar

**Decision**: Add an `EditText` with `inputType="textFilter|textNoSuggestions"` and `hint="Search apps..."` to `dialog_whitelist_picker.xml`, positioned between the title and the RecyclerView. In `WhitelistPickerDialog.kt`, store the full `apps` list and add a `TextWatcher` that filters the adapter's displayed list based on the query. The adapter needs to support `submitList` or a `filter` method.

**Rationale**: Consistent with the app drawer's existing search pattern. Real-time filtering gives instant feedback.

**Implementation detail**: The `WhitelistAdapter` currently takes a fixed `List<AppInfo>` in its constructor. We need to make it a `ListAdapter` (or add a `updateList` method) so the filter can update the displayed items while preserving selection state in the `currentSelected` set.

### D3: App drawer keyboard auto-focus

**Decision**: Use `setMenuVisibility(isMenuVisible: Boolean)` override in `AppDrawerFragment`. When `isMenuVisible` becomes `true`, request focus on `etSearch` and show the soft keyboard via `InputMethodManager.showSoftInput()`. When it becomes `false`, hide the keyboard.

**Rationale**: `setMenuVisibility` is called by ViewPager2 when a fragment becomes the active page. This is the standard hook for detecting page visibility in a pager. `onResume` doesn't work because ViewPager2 keeps offscreen fragments in `RESUMED` state.

**Alternative considered**: `registerOnPageChangeCallback` in the Activity — more coupling between Activity and Fragment, less encapsulated.

### D4: Overlay permission on first launch

**Decision**: In `LauncherActivity.onCreate()`, after the home launcher request block, add:
```kotlin
if (!Settings.canDrawOverlays(this)) {
    val intent = Intent(
        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
        Uri.parse("package:$packageName")
    )
    startActivity(intent)
}
```

Remove the duplicate overlay permission check from `handleStateChange()` for `TIMED_UNLOCK` — it's now handled at startup.

**Rationale**: Requesting early means the permission is already granted when the user first triggers a timed unlock. No interruption to the unproductive session flow. The user sees: home launcher dialog → overlay permission settings (one-time setup).

## Risks / Trade-offs

- **Risk**: Auto-showing keyboard on app drawer entry may be annoying if the user wants to browse, not search → **Mitigation**: The user can always dismiss the keyboard by scrolling or pressing back. Since the primary app drawer use case is finding a specific app, keyboard-first is the right default for a launcher.
- **Risk**: Overlay permission `startActivity` is not using an Activity Result contract, so we don't know if the user granted it → **Mitigation**: Same pattern as the current code in `handleStateChange`. The overlay permission screen is a system Settings page, not a dialog. If denied, the timer overlay just won't show (timer still works via notification).
