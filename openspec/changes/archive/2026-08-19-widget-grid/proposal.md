## Why

Widgets currently have two critical issues:

1. **Only full-width widgets work** — `createAndAddWidgetView()` uses `MATCH_PARENT` width and `WRAP_CONTENT` height in a vertical `LinearLayout`. Widgets that don't span the full screen width fail to render ("unable to load widget" error) because `updateAppWidgetSize()` is never called, so the widget provider doesn't know its allocated dimensions.

2. **No side-by-side or resize support** — The vertical `LinearLayout` container can only stack widgets top-to-bottom at full width. There's no way to place two small widgets next to each other, and no resize capability.

## What Changes

- Replace the vertical `LinearLayout` widget container with a `GridLayout` (4 columns × unlimited rows, scrollable)
- Each cell is `screenWidth / 4` wide × `80dp` tall
- When adding a widget, compute its cell span from `AppWidgetProviderInfo.minWidth/minHeight` (or `minResizeWidth/minResizeHeight` for the minimum). Widgets narrower than 4 columns can sit side-by-side.
- Widgets that don't fill a row exactly (e.g., 3 cols on a 4-col grid) snap up to the nearest row boundary — remaining space is left empty or the widget is stretched to fill
- Call `updateAppWidgetSize()` on every widget with its actual dp dimensions — this fixes the "unable to load" bug
- Long-press a widget → options: "Remove" (existing) and "Resize" (Small 2col / Medium 3col / Large 4col)
- Widget size preferences are persisted alongside widget IDs so resize survives restart
- Both `HomeFragment` and `IntentEntryFragment` share this new grid container approach

## Capabilities

### Modified Capabilities

- `widgets`: Widget container changed from vertical LinearLayout to 4-column GridLayout with cell-based sizing, resize support, and proper `updateAppWidgetSize()` calls

## Impact

- **New files**: `WidgetGridLayout.kt` (custom ViewGroup or helper that manages grid placement and cell arithmetic)
- **Modified files**: `fragment_home.xml` (LinearLayout → GridLayout inside ScrollView), `fragment_intent_entry.xml` (same), `HomeFragment.kt` (grid placement logic, resize menu), `IntentEntryFragment.kt` (same), `SettingsPreferences.kt` (persist widget column/row spans alongside IDs), `LauncherAppWidgetHostView.kt` (call `updateAppWidgetSize()`)
- **No new dependencies**
