## Why

The App Drawer screen (index 2 in the pager) is currently a placeholder. Users need to discover, search, and launch their installed apps from within the Autonomy launcher. Without a functional app drawer, the launcher is unusable as a daily driver — users would have to switch back to the stock launcher to open any app.

## What Changes

- Replace the placeholder AppDrawerFragment with a fully functional app list
- Query `PackageManager` for all launchable apps (using `QUERY_ALL_PACKAGES` permission)
- Display apps in an alphabetical `RecyclerView` list with icon + name (matching Stitch mockup)
- Add a search/filter bar at the top of the drawer to filter apps in real-time
- Tapping an app launches it via its launch intent
- Add `QUERY_ALL_PACKAGES` permission to the manifest

## Capabilities

### New Capabilities

- `app-drawer`: Discovering installed apps via PackageManager, displaying them in a searchable alphabetical list, and launching apps on tap

### Modified Capabilities

- `screen-pager`: The placeholder App Drawer requirement is replaced with a functional app drawer screen

## Impact

- **AndroidManifest.xml**: Add `QUERY_ALL_PACKAGES` permission
- **New files**: `AppInfo.kt` (data class), `AppRepository.kt` (PackageManager queries), `AppListAdapter.kt` (RecyclerView adapter), `item_app.xml` (list item layout)
- **Modified files**: `AppDrawerFragment.kt` (from placeholder to full implementation), `fragment_app_drawer.xml` (from placeholder to RecyclerView + search bar)
- **Dependencies**: `androidx.recyclerview:recyclerview` (may already be transitive via Material, but explicit declaration is safer)
