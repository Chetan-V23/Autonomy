## 1. Theme — Full Wallpaper Transparency

- [x] 1.1 Update `themes.xml` — add `android:windowShowWallpaper=true`, `android:windowBackground=@android:color/transparent`, `android:statusBarColor=@android:color/transparent`, `android:navigationBarColor=@android:color/transparent`
- [x] 1.2 Update `fragment_intent_entry.xml` — set root background to `@android:color/transparent`
- [x] 1.3 Update `fragment_app_drawer.xml` — set root background to `@android:color/transparent` (or keep a light scrim for readability of the list)
- [x] 1.4 Create `fragment_home.xml` (index 0) — transparent background, with:
  - ScrollView for widgets (vertical stack)
  - HorizontalScrollView for quick access icons
  - "Unlocks today: N" text at the bottom with text shadow

## 2. Intent Entry Redesign (Bottom Bar)

- [x] 2.1 Redesign `fragment_intent_entry.xml` — ConstraintLayout with:
  - Transparent root background
  - ScrollView for widgets (top area)
  - HorizontalScrollView for quick access icons (above intent bar)
  - Bottom bar (CardView or elevated LinearLayout anchored to bottom): intention EditText + Submit button, solid surface background, `elevation="8dp"`
  - Remove "Autonomy" header, settings gear icon, "Unlocks today" counter from this screen
- [x] 2.2 Update `IntentEntryFragment.kt` — adapt to the new layout (find new view IDs), add long-press listener on root for customization menu, add widget hosting logic

## 3. Home Fragment (Index 0)

- [x] 3.1 Create `HomeFragment.kt` — observes `LauncherViewModel.unlocksToday`, manages widgets and quick access icons for index 0, registers long-press listener for customization menu
- [x] 3.2 Update `LauncherPagerAdapter.kt` — replace `StatsFragment` at index 0 with `HomeFragment`

## 4. Widget Host Manager

- [x] 4.1 Create `WidgetHostManager.kt` — singleton with `AppWidgetHost(context, HOST_ID=1024)`: `init(context)`, `startListening()`, `stopListening()`, `allocateId(): Int`, `deleteId(id)`, `createView(context, id, info): AppWidgetHostView`
- [x] 4.2 Update `LauncherActivity.kt` — call `WidgetHostManager.init(this)` in `onCreate`, `startListening()` in `onStart()`, `stopListening()` in `onStop()`

## 5. Widget Persistence

- [x] 5.1 Update `SettingsPreferences.kt` — add `getWidgetIds(screenIndex: Int): List<Int>`, `addWidgetId(screenIndex: Int, id: Int)`, `removeWidgetId(screenIndex: Int, id: Int)` using comma-separated strings per screen key (`widget_ids_0`, `widget_ids_1`)

## 6. Widget Add/Remove Flow

- [x] 6.1 In `HomeFragment` and `IntentEntryFragment` — implement `registerForActivityResult` for widget picker (`ACTION_APPWIDGET_PICK`). On result: create `AppWidgetHostView`, add to widget container, persist ID.
- [x] 6.2 On widget long-press — show `AlertDialog` ("Remove widget?"), on confirm: `deleteId(id)`, remove view, remove from prefs
- [x] 6.3 Validate persisted widget IDs on load — check `AppWidgetManager.getAppWidgetInfo(id)` is not null, remove stale entries

## 7. Quick Access Icons

- [x] 7.1 Update `SettingsPreferences.kt` — add `getQuickAccessApps(screenIndex: Int): List<String>`, `addQuickAccessApp(screenIndex: Int, componentKey: String)`, `removeQuickAccessApp(screenIndex: Int, componentKey: String)` using comma-separated strings per screen key (`quick_access_0`, `quick_access_1`)
- [x] 7.2 In `HomeFragment` and `IntentEntryFragment` — load quick access apps from prefs, display as horizontal icon row using a `HorizontalScrollView` with `LinearLayout`. Each icon is 48dp, clickable (launches app regardless of lock state). Long-press → "Remove" dialog.
- [x] 7.3 Verify stale quick access entries — check package still exists on load, remove silently if uninstalled

## 8. Home Screen Long-Press Menu

- [x] 8.1 Create `HomeScreenCustomizeSheet.kt` — `BottomSheetDialogFragment` with two options: "Widgets" (icon + text) and "Wallpaper" (icon + text)
- [x] 8.2 Create `dialog_home_customize.xml` — layout for the bottom sheet
- [x] 8.3 In `HomeFragment` and `IntentEntryFragment` — `setOnLongClickListener` on root view, on long-press show `HomeScreenCustomizeSheet`
- [x] 8.4 "Widgets" action → launch widget picker flow (from task 6.1)
- [x] 8.5 "Wallpaper" action → `startActivity(Intent(Intent.ACTION_SET_WALLPAPER))`

## 9. App Drawer Long-Press Context Menu

- [x] 9.1 Update `AppListAdapter.kt` — add `onItemLongClick: (AppInfo, View) -> Unit` callback parameter. In `ViewHolder.init`, set `itemView.setOnLongClickListener` to invoke callback
- [x] 9.2 Update `AppDrawerFragment.kt` — on long-press callback, show a `PopupMenu` anchored to the view with "Uninstall" and "Add to Home Screen"
- [x] 9.3 "Uninstall" → launch `Intent(Intent.ACTION_DELETE, Uri.parse("package:$packageName"))` (personal profile) or `launcherApps.startAppDetailsActivity()` (work profile)
- [x] 9.4 "Add to Home Screen" → add to quick access prefs for screen index 1 (Intent Entry), show Toast confirmation

## 10. Stats Removal

- [x] 10.1 Delete `StatsFragment.kt`, `StatsViewModel.kt`, `BarChartView.kt`
- [x] 10.2 Delete `fragment_stats.xml`
- [x] 10.3 Keep `UsageEventDatabase`, `UsageEventDao`, `UsageEventRepository`, `UsageEvent`, `UsageEventType` — used by unlock counter
- [x] 10.4 Move settings gear icon access point — since the Intent Entry header is removed, add a small settings gear to the long-press bottom sheet or to the HomeFragment header

## 11. Verification

- [x] 11.1 Build with `./gradlew assembleDebug` — no errors
- [x] 11.2 Verify wallpaper fully visible on all 3 screens
- [x] 11.3 Verify intent bar at bottom of index 1 with shadow, text entry works
- [x] 11.4 Verify "Unlocks today" counter on index 0
- [x] 11.5 Verify long-press on home screen shows Widgets/Wallpaper menu
- [x] 11.6 Verify widget picker adds a widget to the correct screen
- [x] 11.7 Verify widget long-press removes widget
- [x] 11.8 Verify widgets persist across restart
- [x] 11.9 Verify quick access icons display and launch apps
- [x] 11.10 Verify long-press app drawer icon shows Uninstall / Add to Home Screen
- [x] 11.11 Verify "Add to Home Screen" adds quick access icon to index 1
- [x] 11.12 Verify "Uninstall" opens system uninstall dialog
- [x] 11.13 Verify settings page is still accessible (via long-press menu or other entry point)
