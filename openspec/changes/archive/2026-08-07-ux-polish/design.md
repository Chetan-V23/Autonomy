## Context

The launcher has three screens in a ViewPager2 (Stats at index 0, Intent Entry at index 1, App Drawer at index 2). Each fragment layout uses `android:padding="20dp"` and a solid `@color/surface_dim` background. The theme sets `android:statusBarColor` to the same `surface_dim`, so the status bar blends with the background but the content starts at y=0 and the top 20dp padding isn't enough to clear the status bar on most devices (~24-48dp).

The app drawer loads apps once in `onViewCreated` and uses a search `EditText` for filtering. The text persists because ViewPager2 retains the fragment across page changes (offscreenPageLimit default behavior), and `onResume` doesn't clear the search.

The default launcher prompt uses `startActivity(roleManager.createRequestRoleIntent(...))` which silently fails — the RoleManager intent must be launched with `startActivityForResult` or the Activity Result API.

## Goals / Non-Goals

**Goals:**
- Clear app drawer search text when a user launches an app (before `startActivity`)
- Clear app drawer search text on `onResume` as a catch-all for any return path
- Apply dynamic status bar inset padding to all three fragment root layouts
- Fix home launcher dialog to use `registerForActivityResult` with `StartActivityForResult`

**Non-Goals:**
- Changing the edge-to-edge / transparent status bar approach — we keep the current opaque status bar
- Adding `fitsSystemWindows="true"` at the activity level — would affect the ViewPager itself, we handle it per-fragment
- Navigation bar inset handling — not reported as an issue

## Decisions

### D1: Clear search text via both launch callback and onResume

**Decision**: Clear `etSearch.text` in two places: (1) immediately before `startActivity(launchIntent)` in the `launchApp()` method, and (2) in `onResume()` as a safety net.

**Rationale**: Clearing before launch ensures the list is reset before the user even sees the drawer again. `onResume` catches edge cases like the user returning via back navigation or the launched app crashing immediately.

### D2: Status bar insets via ViewCompat.setOnApplyWindowInsetsListener

**Decision**: In each fragment's `onViewCreated`, use `ViewCompat.setOnApplyWindowInsetsListener` on the root view to get the actual status bar height, then add it as top padding (in addition to the existing 20dp content padding).

**Rationale**: This is the modern, correct way to handle insets. Hardcoding a pixel value would break across devices. `setOnApplyWindowInsetsListener` gives the exact status bar height for the device and orientation. We add it as extra top padding on the root ConstraintLayout, preserving the existing 20dp horizontal padding.

**Alternatives considered**: `fitsSystemWindows="true"` on the root — this can have unexpected side effects with ConstraintLayout and ViewPager2 (it consumes the insets and may cause inconsistent behavior across fragments).

### D3: registerForActivityResult for RoleManager

**Decision**: Replace `startActivity(roleManager.createRequestRoleIntent(...))` with a `registerForActivityResult(ActivityResultContracts.StartActivityForResult())` callback registered in `LauncherActivity`, and launch via `launcher.launch(intent)`.

**Rationale**: The RoleManager intent requires the activity result flow to actually show the dialog. Plain `startActivity` doesn't work for role requests on modern Android. Using the Activity Result API is the current best practice (the older `startActivityForResult` is deprecated).

## Risks / Trade-offs

- **Risk**: `onResume` may fire at unexpected times (e.g., returning from permission dialogs) and clear search text when the user didn't intend it → **Mitigation**: Acceptable since the user is unlikely to be mid-search when a permission dialog appears. Clearing is always better than showing a stale filter.
- **Trade-off**: Per-fragment inset handling means repeating the listener in three places → acceptable for three fragments. If more fragments are added, this could be extracted to a base fragment.
