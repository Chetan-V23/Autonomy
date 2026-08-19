## MODIFIED Requirements

### Requirement: Grid-based widget layout
Widgets SHALL be placed in a 4-column grid with dynamic rows instead of a vertical stack.

#### Scenario: Widget cell sizing
- **WHEN** a widget is added
- **THEN** the widget SHALL be sized based on its `AppWidgetProviderInfo` min dimensions converted to grid cell spans (columns × rows)
- **AND** each cell SHALL be `screenWidth / 4` wide and `80dp` tall
- **AND** `updateAppWidgetSize()` SHALL be called with the widget's actual dp dimensions

#### Scenario: Side-by-side widgets
- **WHEN** two widgets each occupy 2 or fewer columns
- **THEN** they SHALL be placed side-by-side on the same row

#### Scenario: Auto-placement
- **WHEN** widgets are added to the grid
- **THEN** they SHALL be placed left-to-right, top-to-bottom in the order they were added

#### Scenario: Snap-up for odd spans
- **WHEN** a widget occupies 3 columns (leaving 1 column empty)
- **THEN** the widget SHALL be snapped to 4 columns (full width)

### Requirement: Widget resize
Users SHALL be able to resize widgets via a long-press menu.

#### Scenario: Resize options
- **WHEN** the user long-presses a widget
- **THEN** a dialog SHALL appear with options: "Small" (2 cols), "Large" (4 cols), and "Remove"

#### Scenario: Resize persistence
- **WHEN** the user resizes a widget
- **THEN** the new size SHALL be persisted and restored on launcher restart
- **AND** `updateAppWidgetSize()` SHALL be called with the new dimensions

### Requirement: All widget sizes supported
The launcher SHALL correctly render widgets of any size, not just full-width.

#### Scenario: Non-full-width widget
- **WHEN** a widget's preferred size is less than full screen width
- **THEN** the widget SHALL render at its computed cell span without errors
- **AND** no "unable to load widget" error SHALL occur
