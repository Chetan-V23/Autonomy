## Context

Both `HomeFragment` and `IntentEntryFragment` have identical widget hosting code. Each uses a vertical `LinearLayout` (`widgetContainer`) inside a `NestedScrollView`. Widgets are added with `MATCH_PARENT` width and `WRAP_CONTENT` height. `updateAppWidgetSize()` is never called, which is the root cause of the "unable to load widget" error for non-full-width widgets.

`AppWidgetProviderInfo` exposes:
- `minWidth` / `minHeight` — minimum size the widget can be displayed at
- `minResizeWidth` / `minResizeHeight` — minimum size the widget can be resized to (API 31+)
- `maxResizeWidth` / `maxResizeHeight` — maximum resize dimensions (API 31+)
- `targetCellWidth` / `targetCellHeight` — target cell count (API 31+, may be 0)

Widget sizes in `AppWidgetProviderInfo` are in dp. Android's convention for converting dp to cell count: `cellCount = (sizeDp + 2) / (cellSizeDp)` (approximate, varies by launcher).

## Goals / Non-Goals

**Goals:**
- 4-column grid layout for widgets with dynamic rows
- Proper `updateAppWidgetSize()` calls so all widgets can render
- Side-by-side widget placement (e.g., two 2-col widgets on one row)
- Widget resize via long-press menu (Small/Medium/Large = 2/3/4 columns)
- Persist widget spans alongside IDs
- Shared implementation between HomeFragment and IntentEntryFragment

**Non-Goals:**
- Drag-and-drop repositioning — widgets auto-place in order
- Free-form grid placement — widgets fill rows left-to-right, top-to-bottom
- Row height customization — row height is fixed at 80dp
- Widget overlap or stacking

## Decisions

### D1: Grid implementation — GridLayout

**Decision**: Replace the `LinearLayout` widget container with `android.widget.GridLayout` set to `columnCount=4`. Each widget's `GridLayout.LayoutParams` specifies `columnSpec` (with span) and `rowSpec` (with span). The GridLayout sits inside the existing `NestedScrollView`.

```xml
<GridLayout
    android:id="@+id/widgetGrid"
    android:columnCount="4"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal" />
```

**Rationale**: `GridLayout` is a framework view that handles cell-based layout natively. No custom ViewGroup needed. `orientation="horizontal"` fills cells left-to-right, wrapping to next row.

### D2: Cell dimensions

**Decision**:
- Column width: computed at runtime as `(screenWidthPx - horizontalPadding) / 4`
- Row height: fixed at `80dp` (converted to px)
- Cell dimensions are calculated once in `onViewCreated` and reused

**Rationale**: 80dp per row is a good balance — a 2-row widget is 160dp (comfortable for clocks, weather), a 4-row widget is 320dp (good for calendars, notes).

### D3: Computing widget cell span from AppWidgetProviderInfo

**Decision**:
```kotlin
fun computeSpan(info: AppWidgetProviderInfo, cellWidthDp: Float, cellHeightDp: Float): Pair<Int, Int> {
    // Use targetCellWidth/Height if available (API 31+)
    val colSpan = if (Build.VERSION.SDK_INT >= 31 && info.targetCellWidth > 0) {
        info.targetCellWidth.coerceIn(1, 4)
    } else {
        // Convert minWidth dp to cell count
        val minWidthDp = info.minWidth.toFloat() / Resources.getSystem().displayMetrics.density
        ((minWidthDp + cellWidthDp - 1) / cellWidthDp).toInt().coerceIn(1, 4)
    }
    
    val rowSpan = if (Build.VERSION.SDK_INT >= 31 && info.targetCellHeight > 0) {
        info.targetCellHeight.coerceAtLeast(1)
    } else {
        val minHeightDp = info.minHeight.toFloat() / Resources.getSystem().displayMetrics.density
        ((minHeightDp + cellHeightDp - 1) / cellHeightDp).toInt().coerceAtLeast(1)
    }
    
    return Pair(colSpan, rowSpan)
}
```

**Rationale**: `targetCellWidth/Height` is the modern way (API 31+) to get the widget's preferred cell span. For older widgets, we compute from `minWidth/minHeight`. Column span is clamped to 1..4 (grid width). Row span has no upper limit.

### D4: Snap-up for odd-sized widgets

**Decision**: If a widget's computed colSpan doesn't leave enough room for another widget on the same row (i.e., remaining columns < 2), snap up to 4 columns. Specifically:
- 1 col → keep as 1 (3 cols remaining, enough for another widget)
- 2 col → keep as 2 (2 cols remaining, enough for a pair)
- 3 col → snap to 4 (1 col remaining is useless)

**Rationale**: A 1-column gap can't fit any meaningful widget. Snapping 3→4 prevents dead space.

### D5: updateAppWidgetSize() on every widget

**Decision**: After creating an `AppWidgetHostView` and setting its layout params, call:
```kotlin
val widthDp = (colSpan * cellWidthPx / density).toInt()
val heightDp = (rowSpan * cellHeightPx / density).toInt()
hostView.updateAppWidgetSize(Bundle(), widthDp, heightDp, widthDp, heightDp)
```

This tells the widget provider exactly how much space it has, fixing the "unable to load" error.

**Rationale**: `updateAppWidgetSize()` is required for widgets to know their render dimensions. Without it, widgets that rely on this call (most modern widgets) fail to render.

### D6: GridLayout LayoutParams for each widget

**Decision**: Each widget view gets:
```kotlin
val lp = GridLayout.LayoutParams().apply {
    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, colSpan)
    rowSpec = GridLayout.spec(GridLayout.UNDEFINED, rowSpan)
    width = colSpan * cellWidthPx
    height = rowSpan * cellHeightPx
    setMargins(marginPx, marginPx, marginPx, marginPx)
}
```

Using `GridLayout.UNDEFINED` for the index lets the GridLayout auto-place widgets left-to-right, top-to-bottom.

### D7: Long-press resize menu

**Decision**: Update the long-press dialog to show three options instead of just "Remove":
- **Small** (2 columns) — if widget's `minResizeWidth` allows
- **Medium** (3 columns → snapped to 4 per D4)
- **Large** (4 columns)
- **Remove**

On resize: update the view's `GridLayout.LayoutParams` with new colSpan, call `updateAppWidgetSize()` with new dimensions, persist the new span.

**Rationale**: Menu-based resize is simpler than drag handles and sufficient for V1.

### D8: Persisting widget spans

**Decision**: Extend the widget persistence format. Currently widget IDs are stored as comma-separated integers (`"1,2,3"`). Change to a format that includes span: `"id:colSpan:rowSpan"` pairs, e.g., `"1:4:2,2:2:2,3:2:2"`.

```kotlin
// Read
fun getWidgetEntries(screenIndex: Int): List<WidgetEntry>  // data class WidgetEntry(id, colSpan, rowSpan)

// Write
fun addWidgetEntry(screenIndex: Int, entry: WidgetEntry)
fun removeWidgetEntry(screenIndex: Int, widgetId: Int)
fun updateWidgetSpan(screenIndex: Int, widgetId: Int, colSpan: Int, rowSpan: Int)
```

**Rationale**: Persisting spans ensures resize survives restart. The `id:col:row` format is backward-compatible — entries without `:` are parsed as full-width (4:2 default).

### D9: Shared widget logic

**Decision**: Extract the widget grid logic (add/remove/resize/load) into a shared helper class `WidgetGridHelper` that both `HomeFragment` and `IntentEntryFragment` use. Each fragment passes its `GridLayout` reference, `screenIndex`, and activity result launchers.

**Rationale**: Both fragments have identical widget code (~100 lines duplicated). A shared helper eliminates duplication and ensures consistent behavior.

## Risks / Trade-offs

- **Risk**: `GridLayout` auto-placement may leave gaps when widgets don't fill a row perfectly → **Mitigation**: The snap-up rule (D4) eliminates the worst case (3-col gaps). 1-col and 2-col gaps are fine since 1-col and 2-col widgets exist.
- **Risk**: Fixed 80dp row height may not match all widgets' ideal aspect ratio → **Mitigation**: Most widgets are designed for cell-based layouts and adapt to available space via `updateAppWidgetSize()`. 80dp is the standard cell height used by AOSP Launcher3.
- **Trade-off**: No drag-and-drop means users can't control exact position → acceptable for V1, widgets auto-place in add order.
