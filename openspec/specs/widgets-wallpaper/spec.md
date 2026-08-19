# widgets-wallpaper Specification

## Purpose
Enables system wallpaper visibility behind the launcher, hosts interactive Android app widgets on home screens, provides a quick access app dock, and adds customization and management menus.

## Requirements

### Requirement: Full wallpaper visibility
The system wallpaper SHALL be fully visible behind the launcher UI with no solid theme background.

#### Scenario: Transparent launcher
- **WHEN** the launcher is displayed on any screen
- **THEN** the user's system wallpaper SHALL be visible
- **AND** the window background SHALL be transparent

#### Scenario: UI readability
- **WHEN** UI elements are displayed over the wallpaper
- **THEN** interactive elements (intent bar, cards) SHALL have elevated surfaces
- **AND** text labels SHALL use text shadows or appropriate contrast for readability

### Requirement: Widget hosting on home screens
Both screen index 0 (Home) and index 1 (Intent Entry) SHALL support hosting Android app widgets via AppWidgetHost.

#### Scenario: Widgets on index 0
- **WHEN** the user navigates to index 0
- **THEN** user-added widgets SHALL be displayed in a vertical scrollable area

#### Scenario: Widgets on index 1 (Intent Entry)
- **WHEN** the user navigates to index 1
- **THEN** user-added widgets SHALL be displayed in a scrollable area between the intent card and quick access dock

#### Scenario: Widget persistence
- **WHEN** the launcher restarts
- **THEN** widgets SHALL be restored from persisted widget IDs per screen

#### Scenario: Stale widget cleanup
- **WHEN** a widget provider app is uninstalled
- **THEN** the stale widget ID SHALL be removed automatically on load

#### Scenario: Long-press to remove widget
- **WHEN** the user long-presses on a hosted widget
- **THEN** a confirmation dialog SHALL appear allowing the user to remove the widget from the home screen

### Requirement: Quick access dock
Both screen index 0 and index 1 SHALL provide a horizontal row of user-pinned app shortcuts.

#### Scenario: Quick access display
- **WHEN** a home screen is displayed
- **THEN** pinned app icons SHALL appear in a horizontal dock near the bottom of the screen

#### Scenario: Quick access persistence
- **WHEN** the launcher restarts
- **THEN** pinned apps SHALL be restored from SharedPreferences per screen

#### Scenario: Disabled state for locked non-whitelisted apps
- **WHEN** the launcher is in the locked state
- **THEN** non-whitelisted quick access apps SHALL be dimmed (alpha 0.4) and disabled from launching
- **AND** whitelisted apps or unlocked apps SHALL be active (alpha 1.0) and launchable

#### Scenario: Long-press to remove shortcut
- **WHEN** the user long-presses a quick access shortcut icon
- **THEN** a confirmation dialog SHALL appear allowing the user to remove the shortcut

### Requirement: Home screen long-press menu
Long-pressing empty wallpaper area on index 0 or index 1 SHALL show a customization bottom sheet.

#### Scenario: Long-press shows menu
- **WHEN** the user long-presses on the empty screen area
- **THEN** a bottom sheet dialog SHALL appear with options: "Wallpaper", "Widgets", and "Home settings"

#### Scenario: Widgets option opens custom widget picker
- **WHEN** the user selects "Widgets"
- **THEN** a spacious Material 3 widget picker bottom sheet SHALL appear with search/filter
- **AND** selecting a widget SHALL bind and add it to the active screen

#### Scenario: Wallpaper option
- **WHEN** the user selects "Wallpaper"
- **THEN** the system wallpaper picker SHALL open

#### Scenario: Home settings option
- **WHEN** the user selects "Home settings"
- **THEN** the launcher Settings screen SHALL open

### Requirement: App drawer long-press context menu
Long-pressing an app item in the app drawer SHALL show a context menu.

#### Scenario: Context menu options
- **WHEN** the user long-presses an app in the drawer
- **THEN** a popup menu SHALL appear with options: "Add to Home Screen" and "Uninstall"

#### Scenario: Add to Home Screen
- **WHEN** the user selects "Add to Home Screen"
- **THEN** the app SHALL be added to the quick access dock on the home screen

#### Scenario: Uninstall
- **WHEN** the user selects "Uninstall"
- **THEN** the system uninstallation flow SHALL be initiated for that app
