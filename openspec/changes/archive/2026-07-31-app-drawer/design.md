## Context

The Autonomy launcher has a three-screen ViewPager2 pager (Change 2). The right-most screen (index 2) is `AppDrawerFragment`, currently showing a placeholder. The Stitch design mockup shows a clean alphabetical app list with a filter bar at the top. The app drawer is the only way users access their installed apps.

The drawer has no locked/unlocked state in this change — that comes in Change 4 (launcher state & locking). In this change, all apps are always visible and launchable.

## Goals / Non-Goals

**Goals:**
- Query PackageManager for all launchable apps and display them alphabetically
- Provide a search/filter bar for real-time filtering by app name
- Launch apps on tap
- Match the Stitch design language (warm beige background, earthy colors, Nunito Sans)

**Non-Goals:**
- Locked/greyed-out state for apps — Change 4
- App categorization or grouping (productive/unproductive) — Change 5+
- App usage tracking or stats — Change 7
- Custom app icons or theming — out of scope

## Decisions

### D1: PackageManager with QUERY_ALL_PACKAGES

**Decision**: Use `PackageManager.queryIntentActivities()` with a `MAIN/LAUNCHER` intent filter to discover all launchable apps. Declare `QUERY_ALL_PACKAGES` in the manifest.

**Rationale**: On Android 11+ (API 30+), package visibility is restricted. Since this is a launcher, `QUERY_ALL_PACKAGES` is the correct approach — launchers are an approved use case for this permission on Google Play. The alternative (`<queries>` with specific package names) is unworkable for a launcher that needs to show all apps.

**Alternatives considered**: Using `LauncherApps` system service — more complex, designed for managed profiles. Overkill for V1.

### D2: AppInfo data class + AppRepository

**Decision**: Create an `AppInfo` data class (`packageName`, `label`, `icon`) and an `AppRepository` class that queries PackageManager and returns a sorted `List<AppInfo>`.

**Rationale**: Clean separation between data fetching and UI. The repository can be reused by future features (e.g., locked state filtering in Change 4). Loading is done on a background thread (via `Dispatchers.IO` in a coroutine) since `queryIntentActivities()` can be slow with many apps.

### D3: RecyclerView with ListAdapter

**Decision**: Use `RecyclerView` with `ListAdapter` (backed by `DiffUtil`) for the app list.

**Rationale**: `ListAdapter` with `DiffUtil.ItemCallback` efficiently handles list updates when the user types in the search bar — only changed items are re-bound. This is critical for smooth filtering performance with 100+ apps.

### D4: Search bar as EditText with TextWatcher

**Decision**: Use a simple `EditText` styled to match the Stitch filter bar design, with a `TextWatcher` that filters the displayed list.

**Rationale**: Simplest approach that works. The filter runs in-memory on the already-loaded app list, so it's fast. No need for a SearchView or dedicated search activity — the EditText with instant filtering is what the Stitch mockup shows.

### D5: Load apps in Fragment.onViewCreated

**Decision**: Load apps when the fragment's view is created, using a coroutine launched from `viewLifecycleOwner.lifecycleScope`.

**Rationale**: ViewPager2 pre-creates adjacent fragments, so the app list may load before the user swipes to it. This is acceptable since app loading is fast (typically <500ms) and means the list is ready when the user arrives. Using `viewLifecycleOwner` ensures the coroutine is cancelled if the view is destroyed.

## Risks / Trade-offs

- **Risk**: App list could be stale if user installs/uninstalls an app while launcher is running → **Mitigation**: Acceptable for V1. Future: register a `PackageManager` broadcast receiver to refresh the list. The list also refreshes on fragment re-creation.
- **Risk**: Very large app lists (200+ apps) could cause slow initial load → **Mitigation**: Loading on `Dispatchers.IO` prevents UI jank. `ListAdapter` with `DiffUtil` handles efficient updates.
- **Trade-off**: No app icon caching — icons are loaded from PackageManager each time → acceptable for V1 since icons are Drawable references (not bitmaps that need decoding).
