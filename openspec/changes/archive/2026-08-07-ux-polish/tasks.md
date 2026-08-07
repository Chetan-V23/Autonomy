## 1. App Drawer Search Clear

- [x] 1.1 Update `AppDrawerFragment.kt` — clear `etSearch.text` and call `filterApps("")` in `launchApp()` before `startActivity`
- [x] 1.2 Update `AppDrawerFragment.kt` — override `onResume()` to clear `etSearch.text` and call `filterApps("")`

## 2. Status Bar Inset Padding

- [x] 2.1 Update `IntentEntryFragment.kt` — add `ViewCompat.setOnApplyWindowInsetsListener` in `onViewCreated` to apply status bar top padding to root layout
- [x] 2.2 Update `AppDrawerFragment.kt` — add `ViewCompat.setOnApplyWindowInsetsListener` in `onViewCreated` to apply status bar top padding to root layout
- [x] 2.3 Update `StatsFragment.kt` — add `ViewCompat.setOnApplyWindowInsetsListener` in `onViewCreated` to apply status bar top padding to root layout

## 3. Default Launcher Dialog Fix

- [x] 3.1 Update `LauncherActivity.kt` — register an `ActivityResultLauncher` using `registerForActivityResult(ActivityResultContracts.StartActivityForResult())` in the class body
- [x] 3.2 Update `LauncherActivity.requestDefaultLauncher()` — replace `startActivity(intent)` with `roleLauncher.launch(intent)`

## 4. Verification

- [x] 4.1 Build with `./gradlew assembleDebug` — no errors
- [x] 4.2 Verify app drawer search text clears after launching an app and returning
- [x] 4.3 Verify all three screens show content below the status bar (not overlapping)
- [x] 4.4 Verify default launcher dialog appears on first install
