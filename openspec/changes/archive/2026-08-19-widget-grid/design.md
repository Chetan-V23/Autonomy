## Context

Option C (GridLayout + menu resize) was attempted and found infeasible. `GridLayout` auto-placement conflicts with widget sizing — widgets couldn't be reliably positioned, and the auto-flow behavior broke when widgets didn't perfectly tile. The core problem: we need **absolute cell-coordinate placement**, not auto-flow.

AOSP Launcher3 uses a ~3000-line `CellLayout` custom ViewGroup. We need a simplified version that handles:
- Cell-based placement with known coordinates
- Resize via drag handles (not drag-to-move for V1)
- Proper `updateAppWidgetSize()` on every size change
- Collision detection when resizing

## Goals / Non-Goals

**Goals:**
- Custom `CellLayout` ViewGroup — 4 columns, dynamic rows, children placed at (cellX, cellY) with (spanX, spanY)
- Drag handles for resize — long-press widget → resize frame appears → drag edge handles to change span
- Handle snapping to cell boundaries
- Collision detection — prevent resizing into another widget's cells
- `updateAppWidgetSize()` on every placement and resize
- Auto-placement for new widgets — find first (cellX, cellY) that fits
- Persist full cell position (cellX, cellY, spanX, spanY) per widget

**Non-Goals:**
- Drag-to-reposition (move widgets between cells) — V2 feature
- Widget overlap/stacking
- Custom row height per widget
- Animated drag feedback (simple snap is sufficient)

## Decisions

### D1: CellLayout — custom ViewGroup

**Decision**: Create `CellLayout` extending `ViewGroup`. It manages a virtual grid of cells. Each child view has `CellLayoutParams(cellX, cellY, spanX, spanY)`.

```
Virtual grid:
  col: 0    1    2    3
row 0: [  Widget A (2×2) ][  Widget B (2×2) ]
row 1: [                 ][                 ]
row 2: [     Widget C (4×1)                  ]
row 3: [          (empty)                    ]
```

In `onMeasure`: compute total height as `maxOccupiedRow * cellHeightPx`. Width is always `match_parent`.

In `onLayout`: for each child, compute pixel position:
```kotlin
val left = cellX * cellWidthPx
val top = cellY * cellHeightPx
val right = left + spanX * cellWidthPx
val bottom = top + spanY * cellHeightPx
child.layout(left, top, right, bottom)
```

### D2: CellLayoutParams — custom LayoutParams

**Decision**:
```kotlin
class CellLayoutParams(
    var cellX: Int = 0,
    var cellY: Int = 0,
    var spanX: Int = 4,
    var spanY: Int = 2,
    var widgetId: Int = -1
) : ViewGroup.LayoutParams(WRAP_CONTENT, WRAP_CONTENT)
```

Each child added to `CellLayout` must have these params. The `widgetId` links the view back to persistence.

### D3: Cell occupation tracking

**Decision**: `CellLayout` maintains a `BooleanArray` grid (or `Array<IntArray>`) tracking which cells are occupied:
```kotlin
private var occupied = Array(MAX_ROWS) { IntArray(COLUMN_COUNT) { -1 } }
// -1 = empty, widgetId = occupied by that widget
```

Used for:
- Finding first available position for a new widget
- Collision detection during resize
- Validating positions on load

### D4: Auto-placement algorithm

**Decision**: When adding a new widget with span (spanX, spanY):
```
for row in 0..MAX_ROWS:
    for col in 0..(COLUMN_COUNT - spanX):
        if all cells in (col..col+spanX-1, row..row+spanY-1) are empty:
            place here, return (col, row)
// If no space found, extend rows
```

Scan top-to-bottom, left-to-right. Place at the first position that fits.

### D5: ResizeFrame — drag handle overlay

**Decision**: When a widget is long-pressed, show a `ResizeFrame` View overlaid on the `CellLayout`. The `ResizeFrame` is a transparent view drawn on top of the selected widget with drag handles on the 4 edges (left, right, top, bottom).

```
┌──────────────────────┐
│  ●──────────────●    │  ← top handle (horizontal bar)
│  │              │    │
│  │   Widget     │    │  ← left/right handles (vertical bars)
│  │              │    │
│  ●──────────────●    │  ← bottom handle
└──────────────────────┘
```

Handle interaction:
- Touch down on a handle → begin drag
- As finger moves, compute the nearest cell boundary
- Preview the new span (highlight cells)
- On touch up → snap to the nearest valid span (check collisions)
- Call `updateAppWidgetSize()` and re-layout

The `ResizeFrame` is added/removed as a child of the `CellLayout` (at highest Z-order) when entering/exiting resize mode.

### D6: Resize constraints

**Decision**: During resize:
- Minimum span: `max(1, widget's minResizeWidth/cellWidth)` × `max(1, widget's minResizeHeight/cellHeight)` — or 1×1 if API < 31
- Maximum span: 4 columns (grid width), no row limit
- Cannot resize into cells occupied by another widget (collision check)
- Snap to 3 cols → still 3 (no auto-snap to 4 in Option A — the user controls sizing via drag handles)

### D7: updateAppWidgetSize() on all size changes

**Decision**: After every placement and resize, call:
```kotlin
val widthDp = (spanX * cellWidthPx / density).toInt()
val heightDp = (spanY * cellHeightPx / density).toInt()
val minWidthDp = (1 * cellWidthPx / density).toInt()
val minHeightDp = (1 * cellHeightPx / density).toInt()
hostView.updateAppWidgetSize(Bundle(), minWidthDp, minHeightDp, widthDp, heightDp)
```

This fixes the "unable to load widget" error for all widget sizes.

### D8: Persistence format

**Decision**: Store widget entries as `"id:cellX:cellY:spanX:spanY"` per screen:
```
widget_cells_0 = "101:0:0:2:2,102:2:0:2:2,103:0:2:4:1"
widget_cells_1 = "104:0:0:4:2"
```

Methods:
```kotlin
data class WidgetCellEntry(val id: Int, val cellX: Int, val cellY: Int, val spanX: Int, val spanY: Int)

fun getWidgetCellEntries(screenIndex: Int): List<WidgetCellEntry>
fun addWidgetCellEntry(screenIndex: Int, entry: WidgetCellEntry)
fun removeWidgetCellEntry(screenIndex: Int, widgetId: Int)
fun updateWidgetCellEntry(screenIndex: Int, widgetId: Int, cellX: Int, cellY: Int, spanX: Int, spanY: Int)
```

Backward compatible: old `"id:colSpan:rowSpan"` entries (from Option C attempt) are parsed as `(id, 0, autoRow, colSpan, rowSpan)`.

### D9: Dismiss resize mode

**Decision**: Tapping anywhere outside the resize frame, or pressing back, dismisses the resize handles and commits the current span. A "Remove" button is shown in the resize frame UI (small trash icon in the corner).

## Risks / Trade-offs

- **Risk**: Custom ViewGroup is significant code (~300-500 lines for CellLayout, ~200 for ResizeFrame) → **Mitigation**: Still far simpler than Launcher3's CellLayout (3000+ lines). We skip drag-to-move, animated previews, and spring-loaded folders.
- **Risk**: Touch handling for resize may conflict with widget's own touch events → **Mitigation**: `LauncherAppWidgetHostView` already intercepts long-press and can enter resize mode. The ResizeFrame is drawn above the widget and consumes drag events.
- **Risk**: Dynamic row count makes ScrollView height calculation tricky → **Mitigation**: CellLayout reports its measured height as `maxRow * cellHeightPx`. The parent ScrollView handles scrolling.
- **Trade-off**: No drag-to-move in V1 — widgets stay where auto-placed → users can resize but not reposition. Acceptable for V1.
