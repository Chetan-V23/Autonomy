# Settings Capability

## Purpose
The settings capability provides user configuration for launcher timer durations and app whitelisting to ensure critical apps remain accessible regardless of lock state.

## Requirements

### Requirement: Settings screen
The application SHALL provide a settings screen accessible from the Intent Entry home screen.

#### Scenario: Settings entry point
- **WHEN** the user taps the gear icon (top-right of the Intent Entry screen, replacing the previous "?" help icon)
- **THEN** the Settings screen SHALL open

#### Scenario: Settings visual design
- **WHEN** the Settings screen is displayed
- **THEN** it SHALL use the Stitch design language (surface_dim `#eed5c8` background, primary `#47583a` accents)
- **AND** it SHALL have a title "Settings" with a back arrow to return to the launcher

### Requirement: Timer duration configuration
The user SHALL be able to choose a custom timer duration for unproductive sessions.

#### Scenario: Timer duration dropdown
- **WHEN** the Settings screen is displayed
- **THEN** a dropdown SHALL show the current timer duration
- **AND** the available options SHALL be: 2, 3, 5, 10, 15 minutes

#### Scenario: Default timer duration
- **WHEN** no timer duration has been configured
- **THEN** the default SHALL be 10 minutes

#### Scenario: Timer duration persistence
- **WHEN** the user selects a new timer duration
- **THEN** the selection SHALL be persisted in SharedPreferences
- **AND** the next unproductive session timer SHALL use the new duration

### Requirement: App whitelist management
The user SHALL be able to designate apps as always-accessible, regardless of launcher lock state.

#### Scenario: Whitelist add tile
- **WHEN** the Settings screen is displayed
- **THEN** an "Always Accessible Apps" section SHALL be shown
- **AND** a tile with a "+" icon SHALL be available to add apps to the whitelist

#### Scenario: Whitelist picker dialog
- **WHEN** the user taps the "+" tile
- **THEN** a multi-select dialog SHALL open showing all installed apps
- **AND** already-whitelisted apps SHALL be pre-selected
- **AND** the user SHALL be able to select or deselect apps
- **AND** tapping "Done" SHALL save the updated whitelist

#### Scenario: Whitelisted apps icon list
- **WHEN** apps have been added to the whitelist
- **THEN** a horizontal scrollable list of their icons SHALL appear below the add tile

#### Scenario: Whitelist persistence
- **WHEN** the user modifies the whitelist
- **THEN** the updated set of package names SHALL be persisted in SharedPreferences

### Requirement: Settings page visual padding
The settings page options SHALL have adequate padding for visual clarity.

#### Scenario: Content padding
- **WHEN** the Settings screen is displayed
- **THEN** the timer dropdown and whitelist sections SHALL have visible horizontal padding
- **AND** options SHALL NOT appear flush against the edges

### Requirement: Whitelist picker search
The whitelist picker dialog SHALL have a search bar for filtering apps.

#### Scenario: Search bar present
- **WHEN** the whitelist picker dialog opens
- **THEN** a search bar with hint "Search apps..." SHALL appear above the app list

#### Scenario: Real-time filtering
- **WHEN** the user types in the search bar
- **THEN** the app list SHALL filter in real-time to show only matching apps
- **AND** selection state (checked/unchecked) SHALL be preserved across filter changes

### Requirement: Whitelisted apps always enabled in app drawer
Whitelisted apps SHALL remain fully enabled in the app drawer even when the launcher is in LOCKED state.

#### Scenario: Whitelisted app appearance when locked
- **WHEN** the launcher is in LOCKED state
- **AND** an app is in the whitelist
- **THEN** the app icon SHALL display at full opacity (not greyed out)
- **AND** the app label SHALL display at full opacity
- **AND** the app SHALL be clickable and launchable

#### Scenario: Non-whitelisted app when locked (unchanged)
- **WHEN** the launcher is in LOCKED state
- **AND** an app is NOT in the whitelist
- **THEN** the app SHALL remain greyed out and non-clickable (existing behavior)
