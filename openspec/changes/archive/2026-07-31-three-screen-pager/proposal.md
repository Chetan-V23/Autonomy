## Why

The launcher skeleton (Change 1) displays a single-screen intent entry. The full Autonomy launcher requires three screens — Stats, Intent Entry, and App Drawer — navigable by horizontal swipe. Without this pager infrastructure, subsequent changes (app drawer, stats display) have no screens to build into.

## What Changes

- **BREAKING**: Refactor `LauncherActivity` from a single-layout activity to a `ViewPager2` host with a `FragmentStateAdapter`
- Extract the existing intent entry UI into `IntentEntryFragment` (Screen 1, center page — the home page)
- Add placeholder `StatsFragment` (Screen 3, left of home)
- Add placeholder `AppDrawerFragment` (Screen 2, right of home)
- ViewPager2 starts on the center page (IntentEntryFragment) on every launch
- Navigation is swipe-only — no bottom navigation bar
- Home button and `onNewIntent` reset the pager to the IntentEntryFragment page

## Capabilities

### New Capabilities

- `screen-pager`: Horizontal swipe navigation between three launcher screens using ViewPager2 and fragments, with the intent entry screen as the default home page

### Modified Capabilities

- `launcher-shell`: The home screen display requirement changes from a single layout to a ViewPager2 host. The `onNewIntent` behavior now resets the pager to the home page (IntentEntryFragment).

## Impact

- **LauncherActivity**: Rewritten from `setContentView(layout)` to hosting a `ViewPager2` with a `FragmentStateAdapter`
- **New files**: `IntentEntryFragment.kt`, `StatsFragment.kt`, `AppDrawerFragment.kt`, `LauncherPagerAdapter.kt`, `fragment_intent_entry.xml`, `fragment_stats.xml`, `fragment_app_drawer.xml`
- **Modified files**: `LauncherActivity.kt`, `activity_launcher.xml`
- **Dependencies**: `androidx.viewpager2:viewpager2` added to version catalog
