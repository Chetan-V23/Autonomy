## Why

Two critical gaps make the app drawer incomplete for daily use:

1. **Work profile apps are missing** — `PackageManager.queryIntentActivities()` only queries the current (personal) user profile. Apps installed under a managed work profile (Google Workspace, Intune, etc.) are invisible. For users who rely on work apps like Slack, Teams, or corporate email, this makes Autonomy unusable as a primary launcher.

2. **Newly installed and recently enabled apps don't appear** — The app list is loaded once in `AppDrawerFragment.onViewCreated()` and cached in `allApps`. There is no listener for package changes (install, uninstall, enable, disable). The user must kill the launcher process to see new apps.

## What Changes

- Migrate `AppRepository` from `PackageManager.queryIntentActivities()` to `LauncherApps.getActivityList()` which enumerates apps across all user profiles (personal + work)
- Add a `UserHandle` field to `AppInfo` to distinguish personal vs. work profile apps and launch them correctly via `LauncherApps.startMainActivity()`
- Register a `LauncherApps.Callback` in `AppDrawerFragment` to receive real-time notifications of package add/remove/change across all profiles
- Update the app launch logic to use `LauncherApps.startMainActivity()` instead of `PackageManager.getLaunchIntentForPackage()` — this correctly handles cross-profile launching

## Capabilities

### Modified Capabilities

- `app-drawer`: The app drawer now discovers and displays apps from all user profiles (personal + work), and dynamically updates when apps are installed, uninstalled, or enabled/disabled

## Impact

- **Modified files**: `AppInfo.kt` (add `UserHandle` and `ComponentName` fields), `AppRepository.kt` (rewrite to use `LauncherApps` API), `AppDrawerFragment.kt` (register `LauncherApps.Callback`, update launch logic to use `LauncherApps.startMainActivity()`)
- **No new dependencies** — `LauncherApps` is a system service available since API 21
- **No new permissions** — `LauncherApps` works without additional permissions for launcher apps (the app already has HOME category)
