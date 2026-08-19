## Why

Option C (GridLayout with menu-based resize) was implemented and found to be infeasible — `GridLayout` doesn't provide the level of control needed for a proper widget grid. Widgets need pixel-precise cell-based placement, visual resize handles that snap to grid boundaries, and proper `updateAppWidgetSize()` calls.

The "unable to load widget" error persists because widgets need their host to tell them their exact render dimensions, and a simple GridLayout can't coordinate this properly with its auto-layout behavior.

## What Changes

- Create a custom `CellLayout` ViewGroup that positions children on a virtual 4×N grid with absolute cell coordinates `(cellX, cellY, spanX, spanY)`
- Each cell is `screenWidth / 4` wide × `80dp` tall
- Widget views are placed at exact pixel positions computed from their cell coordinates
- On long-press, a **resize frame** overlay appears around the widget with drag handles on the edges
- Dragging a handle snaps to the nearest cell boundary, updating the widget's span
- `updateAppWidgetSize()` is called with the widget's actual dp dimensions after every placement and resize
- Widget positions and spans are persisted in SharedPreferences
- Auto-placement: new widgets find the first available position that fits their default span
- Both `HomeFragment` and `IntentEntryFragment` use the same `CellLayout`

## Capabilities

### Modified Capabilities

- `widgets`: Widget container changed from LinearLayout to custom CellLayout with cell-based positioning, drag-handle resize, and proper updateAppWidgetSize()

## Impact

- **New files**: `CellLayout.kt` (custom ViewGroup), `CellLayoutParams.kt` (custom LayoutParams), `ResizeFrame.kt` (drag handle overlay), `WidgetCellEntry.kt` (data class for position + span)
- **Modified files**: `fragment_home.xml` (LinearLayout → CellLayout), `fragment_intent_entry.xml` (same), `HomeFragment.kt` (CellLayout integration), `IntentEntryFragment.kt` (same), `SettingsPreferences.kt` (persist cellX, cellY, spanX, spanY per widget), `WidgetGridHelper.kt` (update or replace with CellLayout-aware helper)
- **Deleted files**: None (WidgetGridHelper.kt gets rewritten, not deleted)
- **No new dependencies** — all custom views built on Android framework
