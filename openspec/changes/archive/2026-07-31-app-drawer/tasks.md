## 1. Permissions & Dependencies

- [x] 1.1 Add `QUERY_ALL_PACKAGES` permission to `AndroidManifest.xml`
- [x] 1.2 Add `androidx.recyclerview:recyclerview` to version catalog and `app/build.gradle.kts` (if not already transitive)

## 2. Data Layer

- [x] 2.1 Create `AppInfo.kt` data class — `packageName: String`, `label: String`, `icon: Drawable`
- [x] 2.2 Create `AppRepository.kt` — query `PackageManager.queryIntentActivities()` with `MAIN/LAUNCHER` intent, exclude self, sort alphabetically, return `List<AppInfo>`

## 3. App List UI

- [x] 3.1 Create `item_app.xml` layout — app icon (48dp rounded) + app name, with divider, matching Stitch design
- [x] 3.2 Create `AppListAdapter.kt` — `ListAdapter<AppInfo, ViewHolder>` with `DiffUtil.ItemCallback`, bind icon + label, handle click → launch app
- [x] 3.3 Replace `fragment_app_drawer.xml` — header ("Autonomy"), search `EditText` ("Filter apps..."), `RecyclerView` for the app list

## 4. Fragment Logic

- [x] 4.1 Rewrite `AppDrawerFragment.kt` — load apps via `AppRepository` in a coroutine, wire search `TextWatcher` to filter `AppListAdapter`, handle app tap to launch

## 5. Verification

- [x] 5.1 Build with `./gradlew assembleDebug` — no errors
- [x] 5.2 Verify app list shows all installed apps with icons and names
- [x] 5.3 Verify search bar filters apps in real-time
- [x] 5.4 Verify tapping an app launches it
- [x] 5.5 Verify Autonomy itself does not appear in the app list
