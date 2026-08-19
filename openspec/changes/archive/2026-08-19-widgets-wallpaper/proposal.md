## Why

Autonomy needs to look and behave like a real Android launcher — not a utility app with a solid colored background. The current design places UI elements densely over an opaque `surface_dim` background. A proper launcher shows the user's wallpaper fully, has widgets, quick access icons, and home screen customization via long-press.

## What Changes

### Full Wallpaper Visibility

- The system wallpaper is fully visible on all screens (no scrim)
- The theme window is transparent, status/nav bars are transparent
- UI elements float over the wallpaper with subtle shadows for readability

### Intent Entry Redesign (Index 1 — Home Screen)

- The intent text box and submit button move to the **bottom** of the screen in a card/bar with a subtle shadow
- The rest of the screen is fully wallpaper — available for widgets and quick access icons
- "Autonomy" header removed from this screen — the wallpaper IS the home screen
- The "Unlocks today: N" counter moves to index 0

### Index 0 (Left Screen)

- Full wallpaper background
- Can host widgets (vertical scrollable area)
- Can host quick access icons (horizontal row near bottom)
- "Unlocks today: N" text sits at the bottom of this screen
- Stats page (bar chart, summary cards) is **removed entirely** — the unlock counting logic stays for the counter

### Quick Access Icons (Dock)

- Both index 0 and index 1 have a row of quick access app icons
- These are user-chosen app shortcuts pinned to the home screen
- Displayed as a horizontal row of icons near the bottom of the screen (above the intent bar on idx 1)

### Home Screen Long-Press

- Long-pressing the empty area on index 0 or 1 shows a popup/bottom sheet:
  - **Widgets** → opens system widget picker
  - **Wallpaper** → opens system wallpaper picker
- This matches Pixel Launcher behavior

### App Drawer Long-Press

- Long-pressing an app icon in the app drawer (index 2) shows a context menu:
  - **Uninstall** → launches the system uninstall dialog for the app
  - **Add to Home Screen** → adds the app as a quick access icon on the home screen

### Stats Removal

- Remove `StatsFragment`, `StatsViewModel`, `BarChartView`, `fragment_stats.xml`
- Keep the Room DB, `UsageEventRepository`, and unlock counting logic — it's used by the "Unlocks today" counter
- Remove the stats page from the pager

## Capabilities

### New Capabilities

- `wallpaper`: Full system wallpaper visibility behind transparent launcher
- `widgets`: Widget hosting on index 0 and index 1 via `AppWidgetHost`
- `quick-access`: User-pinned app shortcuts on home screens
- `home-long-press`: Long-press menu for widget/wallpaper selection
- `app-drawer-long-press`: Context menu for uninstall / add to home screen

### Modified Capabilities

- `intent-entry`: Text box and submit button moved to bottom of screen
- `screen-pager`: Stats page replaced with widget-capable page, pager remains 3 screens

### Removed Capabilities

- `stats`: Bar chart and summary cards removed (unlock counter preserved)

## Impact

- **New files**: `HomeFragment.kt` (replaces StatsFragment at idx 0), `fragment_home.xml`, `WidgetHostManager.kt`, `HomeScreenCustomizeSheet.kt` (long-press bottom sheet), `QuickAccessManager.kt` (persists pinned app shortcuts)
- **Major modifications**: `IntentEntryFragment.kt` (bottom bar layout, widget hosting, quick access icons), `fragment_intent_entry.xml` (complete redesign), `AppDrawerFragment.kt` (long-press context menu), `themes.xml` (transparent window + wallpaper), `LauncherPagerAdapter.kt` (replace StatsFragment with HomeFragment)
- **Removed files**: `StatsFragment.kt`, `StatsViewModel.kt`, `BarChartView.kt`, `fragment_stats.xml`
- **No new dependencies** — all framework APIs
