## Context

The launcher currently has 3 pages: Stats (0), Intent Entry (1), App Drawer (2). All use opaque `surface_dim` backgrounds. The Intent Entry screen has the text box, submit button, and "Unlocks today" counter centered in the middle of the screen. Stats has a bar chart and summary cards. This is being redesigned to look and function like a proper Android launcher (Pixel Launcher style).

## Goals / Non-Goals

**Goals:**
- Full wallpaper visibility on all screens (no scrim, fully transparent)
- Intent box + submit button as a bottom bar with subtle shadow
- Widget hosting on both index 0 and index 1
- Quick access (dock) icons on both index 0 and index 1
- Long-press home screen → "Widgets" / "Wallpaper" popup
- Long-press app drawer icon → "Uninstall" / "Add to Home Screen" context menu
- Remove stats page (chart + summary), keep unlock counter
- "Unlocks today: N" moves to bottom of index 0

**Non-Goals:**
- Widget resizing/drag-and-drop — widgets stack vertically for V1
- Multiple home screen pages beyond the existing 3
- Custom icon packs
- App folders on home screen
- Notification dots on quick access icons

## Decisions

### D1: Fully transparent theme

**Decision**: Update `Theme.Autonomy` to:
```xml
<item name="android:windowShowWallpaper">true</item>
<item name="android:windowBackground">@android:color/transparent</item>
<item name="android:statusBarColor">@android:color/transparent</item>
<item name="android:navigationBarColor">@android:color/transparent</item>
```

All fragment root layouts become `android:background="@android:color/transparent"`. No scrim. UI elements that need readability (the intent bar, cards) use their own background with elevation/shadow.

### D2: Intent Entry bottom bar

**Decision**: The Intent Entry screen (index 1) is redesigned:

```
┌─────────────────────────────┐
│                             │
│      (wallpaper visible)    │
│                             │
│      ┌─────────────────┐    │
│      │   [Widget]      │    │
│      └─────────────────┘    │
│      ┌─────────────────┐    │
│      │   [Widget]      │    │
│      └─────────────────┘    │
│                             │
│   ┌──┐ ┌──┐ ┌──┐ ┌──┐     │  ← Quick access icons
│   │📱│ │📧│ │📷│ │🗺│     │
│   └──┘ └──┘ └──┘ └──┘     │
│                             │
│ ┌─────────────────────────┐ │  ← Bottom bar (elevation shadow)
│ │ What's your intention?  │ │
│ │ [_____________________] │ │
│ │         [Submit]        │ │
│ └─────────────────────────┘ │
└─────────────────────────────┘
```

The bottom bar is a `CardView` or `LinearLayout` with `elevation="8dp"` and a solid surface background. It anchors to the bottom of the screen using ConstraintLayout.

### D3: Index 0 (Home Left Screen)

**Decision**: New `HomeFragment` layout:

```
┌─────────────────────────────┐
│                             │
│      (wallpaper visible)    │
│                             │
│      ┌─────────────────┐    │
│      │   [Widget]      │    │
│      └─────────────────┘    │
│                             │
│                             │
│   ┌──┐ ┌──┐ ┌──┐ ┌──┐     │  ← Quick access icons
│   │📱│ │📧│ │📷│ │🗺│     │
│   └──┘ └──┘ └──┘ └──┘     │
│                             │
│       Unlocks today: 5      │  ← Bottom text
└─────────────────────────────┘
```

### D4: AppWidgetHost lifecycle

**Decision**: Create `WidgetHostManager` object (singleton):
- `AppWidgetHost(context, HOST_ID=1024)`
- `init(context)` — creates the host
- `startListening()` / `stopListening()` — called from `LauncherActivity.onStart/onStop`
- `allocateId()` → `Int` — allocates a new widget ID
- `deleteId(id)` → removes a widget
- `createView(context, id, info)` → `AppWidgetHostView`

### D5: Widget persistence per screen

**Decision**: Store widget IDs separately for each screen:
- `SettingsPreferences.getWidgetIds(screenIndex: Int): List<Int>`
- `SettingsPreferences.addWidgetId(screenIndex: Int, id: Int)`
- `SettingsPreferences.removeWidgetId(screenIndex: Int, id: Int)`

Keys: `widget_ids_0`, `widget_ids_1` in SharedPreferences. Stored as comma-separated integers.

### D6: Quick access icons (dock)

**Decision**: Quick access icons are user-chosen app shortcuts displayed as a horizontal row of icons. Stored in `SettingsPreferences` as a list of package names per screen. Displayed in a `RecyclerView` (horizontal) or `LinearLayout` with `HorizontalScrollView`.

Adding: From the app drawer long-press menu → "Add to Home Screen" → adds to the currently active home screen (index 0 or 1).

Removing: Long-press on a quick access icon on the home screen → "Remove" dialog.

Persistence: `SharedPreferences` → `quick_access_0`, `quick_access_1` as comma-separated `componentName|userHandle` strings.

### D7: Long-press home screen menu

**Decision**: Register `setOnLongClickListener` on the root layout of both HomeFragment and IntentEntryFragment. On long-press, show a `BottomSheetDialog` or `PopupMenu` with:
- **Widgets** → launch `AppWidgetManager.ACTION_APPWIDGET_PICK` flow
- **Wallpaper** → launch `Intent(Intent.ACTION_SET_WALLPAPER)` to open the system wallpaper picker

### D8: App drawer long-press context menu

**Decision**: In `AppListAdapter`, detect long-press via `itemView.setOnLongClickListener`. Show a `PopupMenu` anchored to the item with:
- **Uninstall** → `Intent(Intent.ACTION_DELETE, Uri.parse("package:$packageName"))` for personal profile, or `LauncherApps.startAppDetailsActivity()` for work profile
- **Add to Home Screen** → save the app's package/component to quick access preferences, refresh home screen

### D9: Stats removal

**Decision**: Delete `StatsFragment.kt`, `StatsViewModel.kt`, `BarChartView.kt`, `fragment_stats.xml`. Keep:
- Room DB (`UsageEventDatabase`, `UsageEventDao`, `UsageEventRepository`)
- `UsageEvent` entity and `UsageEventType` enum
- All event recording calls in `LauncherViewModel`
- The `unlocksToday` StateFlow in `LauncherViewModel` — used by the counter on index 0

The "Unlocks today: N" text in `HomeFragment` observes `LauncherViewModel.unlocksToday`.

## Risks / Trade-offs

- **Risk**: Text readability over busy wallpapers with no scrim → **Mitigation**: The bottom intent bar has its own solid background with elevation. Quick access icons are recognizable by shape. Widget providers manage their own backgrounds. The "Unlocks today" text can use a text shadow (`android:shadowColor`, `android:shadowRadius`).
- **Risk**: `AppWidgetHost` complexity — config activities, update broadcasts, binding permissions → **Mitigation**: V1 uses the standard flow. `BIND_APPWIDGET` is only needed for pre-installing widgets; user-picked widgets don't need it.
- **Risk**: Quick access icon data could become stale if user uninstalls the app → **Mitigation**: On load, verify each package still exists. Remove stale entries silently.
- **Trade-off**: Stats page completely removed — power users lose the bar chart → accepted by user. Unlock count is preserved as a simple counter.
