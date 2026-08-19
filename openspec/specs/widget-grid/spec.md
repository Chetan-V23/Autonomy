# widget-grid Specification

## Purpose
Enables a 4-column cell-based grid layout (`CellLayout`) for Android app widgets on home screens, with collision detection, automatic free-slot placement, dynamic row expansion, real-time edge drag resizing, and persistent per-screen cell coordinates and spans.

## Requirements

### Requirement: Cell-based widget layout
Widgets SHALL be placed on a custom cell-based grid (CellLayout) with absolute positioning.

#### Scenario: Grid dimensions
- **WHEN** the widget area is displayed
- **THEN** a 4-column grid SHALL be used
- **AND** each cell SHALL be `screenWidth / 4` wide and `80dp` tall
- **AND** rows SHALL grow dynamically as widgets are added

#### Scenario: Widget placement
- **WHEN** a widget is added
- **THEN** it SHALL be auto-placed at the first available position (top-to-bottom, left-to-right) that fits its default span
- **AND** `updateAppWidgetSize()` SHALL be called with actual dp dimensions

#### Scenario: Side-by-side widgets
- **WHEN** two widgets each occupy 2 or fewer columns
- **THEN** they SHALL be placed in adjacent cells on the same row

#### Scenario: Non-full-width widgets
- **WHEN** a widget's preferred size is less than full screen width
- **THEN** it SHALL render at its computed cell span without errors
- **AND** no "unable to load widget" error SHALL occur

### Requirement: Drag-handle resize
Users SHALL be able to resize widgets by dragging edge handles.

#### Scenario: Entering resize mode
- **WHEN** the user long-presses a widget
- **THEN** a resize frame with edge drag handles SHALL appear around the widget
- **AND** a remove button SHALL be visible in the resize frame

#### Scenario: Dragging a handle
- **WHEN** the user drags an edge handle
- **THEN** the widget boundary SHALL snap to the nearest cell boundary
- **AND** the widget SHALL NOT overlap other widgets (collision detection)
- **AND** the minimum span SHALL respect the widget provider's min resize dimensions

#### Scenario: Completing resize
- **WHEN** the user releases a drag handle or taps outside the resize frame
- **THEN** the new span SHALL be committed
- **AND** `updateAppWidgetSize()` SHALL be called with the new dimensions
- **AND** the new position and span SHALL be persisted

### Requirement: Widget position persistence
Widget cell positions and spans SHALL be persisted per screen.

#### Scenario: Persistence format
- **WHEN** a widget is placed or resized
- **THEN** its `(id, cellX, cellY, spanX, spanY)` SHALL be saved to SharedPreferences

#### Scenario: Restore on restart
- **WHEN** the launcher restarts
- **THEN** all widgets SHALL be restored at their saved cell positions with saved spans
