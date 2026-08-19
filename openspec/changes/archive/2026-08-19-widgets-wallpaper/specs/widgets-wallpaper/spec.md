## ADDED Requirements

### Requirement: Full wallpaper visibility
The system wallpaper SHALL be fully visible behind the launcher UI with no scrim or overlay.

#### Scenario: Transparent launcher
- **WHEN** the launcher is displayed on any screen
- **THEN** the user's system wallpaper SHALL be fully visible
- **AND** no semi-transparent overlay SHALL obscure the wallpaper

#### Scenario: UI readability
- **WHEN** UI elements are displayed over the wallpaper
- **THEN** interactive elements (intent bar, cards) SHALL have their own solid backgrounds with elevation shadows
- **AND** text labels SHALL use text shadows for readability

### Requirement: Widget hosting on home screens
Both index 0 and index 1 SHALL support hosting Android app widgets.

#### Scenario: Widgets on index 0
- **WHEN** the user navigates to index 0
- **THEN** user-added widgets SHALL be displayed in a vertical scrollable area

#### Scenario: Widgets on index 1 (Intent Entry)
- **WHEN** the user navigates to index 1
- **THEN** user-added widgets SHALL be displayed above the quick access icons and intent bar

#### Scenario: Widget persistence
- **WHEN** the launcher restarts
- **THEN** widgets SHALL be restored from persisted widget IDs per screen

#### Scenario: Stale widget cleanup
- **WHEN** a widget provider app is uninstalled
- **THEN** the stale widget ID SHALL be removed and no broken view SHALL be shown

### Requirement: Quick access icons
Both index 0 and index 1 SHALL have a horizontal row of user-pinned app shortcuts.

#### Scenario: Quick access display
- **WHEN** a home screen is displayed
- **THEN** pinned app icons SHALL appear in a horizontal row near the bottom of the screen

#### Scenario: Quick access persistence
- **WHEN** the launcher restarts
- **THEN** pinned apps SHALL be restored from SharedPreferences per screen

#### Scenario: Quick access launch
- **WHEN** the user taps a quick access icon
- **THEN** the app SHALL launch regardless of lock state (treated as whitelisted)

### Requirement: Home screen long-press menu
Long-pressing the empty area on index 0 or 1 SHALL show a customization menu.

#### Scenario: Long-press shows menu
- **WHEN** the user long-presses on the wallpaper area of index 0 or 1
- **THEN** a popup or bottom sheet SHALL appear with options: "Widgets" and "Wallpaper"

#### Scenario: Widgets option
- **WHEN** the user selects "Widgets"
- **THEN** the system widget picker SHALL open
- **AND** the selected widget SHALL be added to the current screen

#### Scenario: Wallpaper option
- **WHEN** the user selects "Wallpaper"
- **THEN** the system wallpaper picker SHALL open

### Requirement: App drawer long-press context menu
Long-pressing an app icon in the app drawer SHALL show a context menu.

#### Scenario: Context menu options
- **WHEN** the user long-presses an app icon in the app drawer
- **THEN** a popup menu SHALL appear with: "Uninstall" and "Add to Home Screen"

#### Scenario: Uninstall option
- **WHEN** the user selects "Uninstall"
- **THEN** the system uninstall dialog SHALL open for the selected app

#### Scenario: Add to Home Screen option
- **WHEN** the user selects "Add to Home Screen"
- **THEN** the app SHALL be added as a quick access icon on the home screen (index 1)

## MODIFIED Requirements

### Requirement: Intent Entry layout
The Intent Entry screen SHALL have the text box and submit button at the bottom of the screen.

#### Scenario: Bottom intent bar
- **WHEN** the Intent Entry screen is displayed
- **THEN** the intention text field and submit button SHALL be anchored to the bottom of the screen
- **AND** the bar SHALL have a solid background with elevation shadow for visibility over the wallpaper

### Requirement: Unlocks counter location
The "Unlocks today" counter SHALL appear at the bottom of index 0 instead of the Intent Entry screen.

#### Scenario: Counter on index 0
- **WHEN** the user navigates to index 0
- **THEN** "Unlocks today: N" SHALL be displayed at the bottom of the screen

## REMOVED Requirements

### Requirement: Stats page
The stats page (bar chart, summary cards, filter dropdown) is removed. The unlock counting logic and Room DB persistence are retained for the "Unlocks today" counter.
