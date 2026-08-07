## 1. Data Model Update

- [x] 1.1 Update `AppInfo.kt` — add `userHandle: UserHandle` and `componentName: ComponentName` fields. Override `equals`/`hashCode` to use `componentName` + `userHandle` (exclude `icon`)

## 2. AppRepository Rewrite

- [x] 2.1 Rewrite `AppRepository.kt` — replace `PackageManager.queryIntentActivities()` with `LauncherApps.getActivityList()` across all profiles from `UserManager.getUserProfiles()`
- [x] 2.2 Apply work badge via `PackageManager.getUserBadgedIcon()` for apps where `userHandle != Process.myUserHandle()`
- [x] 2.3 Exclude self (`context.packageName`) from the results
- [x] 2.4 Sort merged results alphabetically (case-insensitive)

## 3. Dynamic App List Updates

- [x] 3.1 Update `AppDrawerFragment.kt` — register a `LauncherApps.Callback` in `onViewCreated()` that triggers app list reload on `onPackageAdded`, `onPackageRemoved`, `onPackageChanged`, `onPackagesAvailable`, `onPackagesUnavailable`
- [x] 3.2 Unregister the callback in `onDestroyView()`
- [x] 3.3 Debounce the reload — use a `Handler.postDelayed` (300ms) to batch rapid callbacks

## 4. Launch Logic Update

- [x] 4.1 Update `AppDrawerFragment.launchApp()` — replace `PackageManager.getLaunchIntentForPackage() → startActivity()` with `LauncherApps.startMainActivity(componentName, userHandle, null, null)`
- [x] 4.2 Handle launch failure gracefully — catch `ActivityNotFoundException` and `SecurityException`, show error Toast

## 5. Verification

- [x] 5.1 Build with `./gradlew assembleDebug` — no errors
- [x] 5.2 Verify personal apps appear in the app drawer
- [x] 5.3 Verify work profile apps appear (if a work profile is configured) with work badge
- [x] 5.4 Verify installing a new app updates the drawer without restart
- [x] 5.5 Verify uninstalling an app removes it from the drawer without restart
- [x] 5.6 Verify launching both personal and work profile apps works correctly
