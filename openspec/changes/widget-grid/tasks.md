## 1. Data Model

- [x] 1.1 Create `WidgetCellEntry.kt` — `data class WidgetCellEntry(val id: Int, val cellX: Int, val cellY: Int, val spanX: Int, val spanY: Int)`
- [x] 1.2 Update `SettingsPreferences.kt` — replace widget persistence with `getWidgetCellEntries(screenIndex): List<WidgetCellEntry>`, `addWidgetCellEntry(screenIndex, entry)`, `removeWidgetCellEntry(screenIndex, widgetId)`, `updateWidgetCellEntry(screenIndex, widgetId, cellX, cellY, spanX, spanY)`. Format: `"id:cellX:cellY:spanX:spanY"` comma-separated.

## 2. CellLayout ViewGroup

- [x] 2.1 Create `CellLayout.kt` — custom `ViewGroup` with:
  - `COLUMN_COUNT = 4`, `CELL_HEIGHT_DP = 80`
  - Properties: `cellWidthPx`, `cellHeightPx` (computed from screen width)
  - `occupied: Array<IntArray>` — grid tracking which cells are taken (cell value = widgetId or -1)
  - Custom `CellLayoutParams(cellX, cellY, spanX, spanY, widgetId)` extending `ViewGroup.LayoutParams`
- [x] 2.2 Implement `onMeasure()` — width = parent width, height = `(maxOccupiedRow + 1) * cellHeightPx` (grows dynamically)
- [x] 2.3 Implement `onLayout()` — for each child, read its `CellLayoutParams` and layout at `(cellX * cellWidthPx, cellY * cellHeightPx, (cellX + spanX) * cellWidthPx, (cellY + spanY) * cellHeightPx)`
- [x] 2.4 Implement `markOccupied(cellX, cellY, spanX, spanY, widgetId)` and `clearOccupied(cellX, cellY, spanX, spanY)` — update the `occupied` grid
- [x] 2.5 Implement `findFirstAvailable(spanX, spanY): Pair<Int, Int>?` — scan top-to-bottom, left-to-right for the first position where all cells in the span are empty. Extend grid rows if needed.
- [x] 2.6 Implement `canPlace(cellX, cellY, spanX, spanY, excludeWidgetId: Int = -1): Boolean` — collision check, returns true if all cells are empty or belong to the excluded widget

## 3. ResizeFrame

- [x] 3.1 Create `ResizeFrame.kt` — a `View` (or `FrameLayout`) drawn on top of a selected widget showing:
  - Semi-transparent border around the widget
  - Drag handles on 4 edges (left, right, top, bottom) — drawn as small circles or bars
  - A small "Remove" (trash) icon button in the top-right corner
- [x] 3.2 Implement touch handling — `onTouchEvent`:
  - `ACTION_DOWN`: determine which handle is being touched (left/right/top/bottom edge, or none)
  - `ACTION_MOVE`: compute the nearest cell boundary from the drag position, preview the new span
  - `ACTION_UP`: validate new span (collision check, min size), commit the resize
- [x] 3.3 Implement `attachTo(cellLayout, widgetView, widgetId, currentCellX, currentCellY, currentSpanX, currentSpanY)` — positions the frame over the widget, shows handles
- [x] 3.4 Implement `detach()` — removes the frame, exits resize mode
- [x] 3.5 On resize commit: callback to fragment with `(widgetId, newCellX, newCellY, newSpanX, newSpanY)` → update CellLayoutParams, re-layout, call `updateAppWidgetSize()`, persist

## 4. CellLayout Integration in Layouts

- [x] 4.1 Update `fragment_home.xml` — replace `LinearLayout` (`widgetContainer`) inside `NestedScrollView` with `CellLayout` (`widgetCellLayout`) with `layout_width="match_parent"`, `layout_height="wrap_content"`
- [x] 4.2 Update `fragment_intent_entry.xml` — same change in the widget scroll area

## 5. Fragment Widget Logic Update

- [x] 5.1 Update `HomeFragment.kt` — replace all `LinearLayout` widget logic with `CellLayout` logic:
  - `createAndAddWidgetView()`: compute default span from `AppWidgetProviderInfo`, call `cellLayout.findFirstAvailable()` for position, create `CellLayoutParams`, add view, mark occupied, call `updateAppWidgetSize()`
  - `loadWidgets()`: read `WidgetCellEntry` list, for each entry create view with persisted (cellX, cellY, spanX, spanY), mark occupied, call `updateAppWidgetSize()`
  - Long-press on widget: show `ResizeFrame` instead of remove dialog
  - Handle `ResizeFrame` callbacks (resize commit, remove)
- [x] 5.2 Update `IntentEntryFragment.kt` — same changes as HomeFragment
- [x] 5.3 Update or replace `WidgetGridHelper.kt` — adapt helper methods for CellLayout (compute span from AppWidgetProviderInfo, updateAppWidgetSize call)

## 6. Resize Flow

- [x] 6.1 In `LauncherAppWidgetHostView` long-press callback → fragment enters resize mode: creates `ResizeFrame`, attaches to CellLayout over the widget
- [x] 6.2 Dragging a handle: `ResizeFrame` computes nearest cell boundary, checks `cellLayout.canPlace()` excluding current widget, previews new bounds (e.g., highlight cells or animate frame)
- [x] 6.3 On touch up: if new span is valid, update `CellLayoutParams` on the widget view, call `cellLayout.clearOccupied()` then `markOccupied()` with new span, call `cellLayout.requestLayout()`, call `updateAppWidgetSize()`, persist via `SettingsPreferences.updateWidgetCellEntry()`
- [x] 6.4 Dismiss: tapping outside the frame or pressing back → `resizeFrame.detach()`, exit resize mode

## 7. Remove Widget in Resize Mode

- [x] 7.1 "Remove" button on `ResizeFrame` → `AlertDialog` confirmation → on confirm: detach resize frame, remove view from CellLayout, `clearOccupied()`, `WidgetHostManager.deleteId()`, `SettingsPreferences.removeWidgetCellEntry()`

## 8. Verification

- [x] 8.1 Build with `./gradlew assembleDebug` — no errors
- [ ] 8.2 Verify: add a 4×2 widget (clock) → auto-placed at (0,0), renders correctly
- [ ] 8.3 Verify: add a 2×2 widget → auto-placed at next available cell
- [ ] 8.4 Verify: add two 2×2 widgets → placed side-by-side
- [ ] 8.5 Verify: long-press widget → resize frame with handles appears
- [ ] 8.6 Verify: drag right handle inward → widget shrinks to fewer columns, snaps to cell boundary
- [ ] 8.7 Verify: drag handle cannot resize into another widget's cells
- [ ] 8.8 Verify: resize commits on touch release, persists across restart
- [ ] 8.9 Verify: `updateAppWidgetSize()` called → no "unable to load widget" errors
- [ ] 8.10 Verify: "Remove" button in resize frame removes widget after confirmation
- [ ] 8.11 Verify: tap outside resize frame dismisses it
