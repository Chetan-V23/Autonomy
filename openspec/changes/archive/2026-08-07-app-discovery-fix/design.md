## Context

The app drawer uses `AppRepository` which calls `PackageManager.queryIntentActivities(ACTION_MAIN + CATEGORY_LAUNCHER)` to discover apps. This returns a `List<ResolveInfo>` for the current user profile only. Work profile apps are in a separate managed user and are invisible to this query.

`AppInfo` currently stores `packageName`, `label`, and `icon`. Launching uses `PackageManager.getLaunchIntentForPackage()` which also only works for the current profile.

The `LauncherApps` system service is the correct API for launchers — it provides `getActivityList(null, userHandle)` to enumerate launchable activities across profiles, and `startMainActivity(componentName, userHandle, ...)` to launch them correctly. It also provides a `Callback` mechanism for real-time package change notifications.

## Goals / Non-Goals

**Goals:**
- Replace `PackageManager` queries with `LauncherApps.getActivityList()` across all user profiles
- Add `UserHandle` and `ComponentName` to `AppInfo` for correct cross-profile launching
- Replace `PackageManager.getLaunchIntentForPackage()` with `LauncherApps.startMainActivity()`
- Register `LauncherApps.Callback` to automatically refresh the app list on install/uninstall/enable/disable
- Work apps display with a small work badge (optional visual indicator)

**Non-Goals:**
- Separate work/personal sections in the drawer — all apps in one sorted list
- Profile-aware search/filtering beyond what already exists
- Handling profile availability changes (work profile paused/disabled) — future work

## Decisions

### D1: LauncherApps.getActivityList() for app discovery

**Decision**: In `AppRepository`, iterate over all profiles from `UserManager.getUserProfiles()` and call `launcherApps.getActivityList(null, userHandle)` for each. Merge results into a single sorted list.

**Rationale**: `getActivityList(null, userHandle)` returns all launchable activities for a given profile (null = all packages). Iterating across profiles gives us personal + work apps. This is the standard approach used by AOSP Launcher3, Nova Launcher, etc.

### D2: Extended AppInfo with UserHandle and ComponentName

**Decision**: Add `userHandle: UserHandle` and `componentName: ComponentName` to `AppInfo`. Mark `AppInfo` as non-data-class or override `equals`/`hashCode` to exclude `icon` (Drawable is not reliably comparable).

**Rationale**: `LauncherApps.startMainActivity()` requires both `ComponentName` and `UserHandle` to launch an app correctly, especially for work profile apps where the package name alone is insufficient. Two apps can have the same package name across profiles (e.g., Chrome personal and Chrome work).

### D3: LauncherApps.Callback for dynamic updates

**Decision**: Register a `LauncherApps.Callback` in `AppDrawerFragment.onViewCreated()` and unregister in `onDestroyView()`. The callback's `onPackageAdded`, `onPackageRemoved`, `onPackageChanged`, and `onPackagesAvailable` / `onPackagesUnavailable` methods trigger a full reload of the app list via `AppRepository`.

**Rationale**: This covers all cases: new installs, uninstalls, updates, enable/disable, and work profile availability changes. A full reload is simple and correct — the app list is small enough (~100-200 items) that a full re-query is negligible. The callback runs on the main thread, so we dispatch the reload to `lifecycleScope`.

### D4: Launch via LauncherApps.startMainActivity()

**Decision**: Replace the current `PackageManager.getLaunchIntentForPackage() → startActivity()` pattern with `launcherApps.startMainActivity(appInfo.componentName, appInfo.userHandle, null, null)`.

**Rationale**: `getLaunchIntentForPackage()` cannot launch work profile apps. `startMainActivity()` handles cross-profile launching correctly, including the necessary permission checks and user switching.

### D5: Work badge indicator (optional visual)

**Decision**: If the app's `UserHandle` is different from `Process.myUserHandle()`, it's a work profile app. Display a small badge overlay on the icon (using `PackageManager.getUserBadgedIcon()`).

**Rationale**: Android provides `getUserBadgedIcon()` which adds the standard work briefcase badge to the icon. This is the same badge users see in their device settings, so it's immediately recognizable.

## Risks / Trade-offs

- **Risk**: `LauncherApps.getActivityList()` may return different results than `queryIntentActivities()` — some system apps or hidden apps may appear/disappear → **Mitigation**: Filter out the launcher's own package, same as before. The results should be a superset.
- **Risk**: `LauncherApps.Callback` fires frequently during bulk installs (e.g., Play Store updates) causing many reloads → **Mitigation**: Debounce the reload with a short delay (300ms) to batch rapid-fire callbacks.
- **Trade-off**: Full reload on every callback vs. incremental add/remove — full reload is simpler and correct for the current scale. If the app list grows to thousands, we can optimize later.
