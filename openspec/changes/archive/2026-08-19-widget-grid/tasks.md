## 1. Widget Data Model

- [x] 1.1 Create `WidgetEntry` data class — `data class WidgetEntry(val id: Int, val colSpan: Int, val rowSpan: Int)` in a new file or within `SettingsPreferences`
- [x] 1.2 Update `SettingsPreferences.kt` — replace `getWidgetIds/addWidgetId/removeWidgetId` with `getWidgetEntries(screenIndex): List<WidgetEntry>`, `addWidgetEntry(screenIndex, entry)`, `removeWidgetEntry(screenIndex, widgetId)`, `updateWidgetSpan(screenIndex, widgetId, colSpan, rowSpan)`. Format: `"id:colSpan:rowSpan"` comma-separated. Backward-compatible: entries without `:` parse as `(id, 4, 2)`.

## 2. Grid Layout

- [x] 2.1 Update `fragment_home.xml` — replace the `LinearLayout` (`widgetContainer`) inside the `NestedScrollView` with a `GridLayout` (`widgetGrid`) with `android:columnCount="4"`, `android:orientation="horizontal"`, `layout_width="match_parent"`, `layout_height="wrap_content"`
- [x] 2.2 Update `fragment_intent_entry.xml` — same change: `LinearLayout` → `GridLayout` in the widget scroll area

## 3. Cell Arithmetic Helper

- [x] 3.1 Create `WidgetGridHelper.kt` — shared helper with:
  - `computeCellDimensions(screenWidthPx, horizontalPaddingPx, density): Pair<Int, Int>` → (cellWidthPx, cellHeightPx) where cellHeight = 80dp
  - `computeSpan(info: AppWidgetProviderInfo, cellWidthDp, cellHeightDp): Pair<Int, Int>` → (colSpan, rowSpan) using `targetCellWidth/Height` (API 31+) or `minWidth/minHeight` fallback
  - `snapColSpan(colSpan: Int): Int` → if colSpan == 3, return 4; else return colSpan as-is

## 4. Widget View Creation with Grid Params

- [x] 4.1 Update `createAndAddWidgetView()` in both fragments — replace `LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT)` with `GridLayout.LayoutParams` using computed `colSpan` and `rowSpan`:
  ```kotlin
  val lp = GridLayout.LayoutParams().apply {
      columnSpec = GridLayout.spec(GridLayout.UNDEFINED, colSpan)
      rowSpec = GridLayout.spec(GridLayout.UNDEFINED, rowSpan)
      width = colSpan * cellWidthPx
      height = rowSpan * cellHeightPx
  }
  ```
- [x] 4.2 Call `updateAppWidgetSize()` after setting layout params:
  ```kotlin
  hostView.updateAppWidgetSize(Bundle(), widthDp, heightDp, widthDp, heightDp)
  ```

## 5. Widget Load with Persisted Spans

- [x] 5.1 Update `loadWidgets()` in both fragments — read `WidgetEntry` list. For each entry, use the persisted `colSpan` and `rowSpan` instead of recomputing from `AppWidgetProviderInfo`. Fall back to computed span if not persisted.

## 6. Long-Press Resize Menu

- [x] 6.1 Update `showRemoveWidgetDialog()` in both fragments → rename to `showWidgetOptionsDialog()`. Show three options:
  - "Small (half width)" → resize to 2 columns, keep current rowSpan
  - "Large (full width)" → resize to 4 columns, keep current rowSpan
  - "Remove" → delete widget (existing behavior)
- [x] 6.2 On resize: update `GridLayout.LayoutParams` on the view, call `updateAppWidgetSize()`, call `SettingsPreferences.updateWidgetSpan()`

## 7. Extract Shared Logic

- [x] 7.1 Move duplicated widget code from `HomeFragment` and `IntentEntryFragment` into `WidgetGridHelper`:
  - `addWidgetToGrid(gridLayout, context, widgetId, info, colSpan, rowSpan, cellWidthPx, cellHeightPx, onLongPress)`
  - `loadAllWidgets(gridLayout, context, screenIndex, cellWidthPx, cellHeightPx, onLongPress)`
  - Both fragments delegate to the helper, passing their `GridLayout` ref and `screenIndex`

## 8. Verification

- [x] 8.1 Build with `./gradlew assembleDebug` — no errors
- [x] 8.2 Verify: add a clock widget (typically 4×2) → renders at full width, no error
- [x] 8.3 Verify: add a weather widget (typically 2×2) → renders at half width
- [x] 8.4 Verify: add two 2×2 widgets → they appear side-by-side on the same row
- [x] 8.5 Verify: long-press widget → "Small" / "Large" / "Remove" options appear
- [x] 8.6 Verify: resize a widget → view updates immediately, persists across restart
- [x] 8.7 Verify: `updateAppWidgetSize()` is called → no "unable to load widget" errors for any widget
- [x] 8.8 Verify: widgets persist correctly with span data across restart
