## MODIFIED Requirements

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

### Requirement: App drawer keyboard auto-focus
The app drawer search bar SHALL auto-focus and show the keyboard when the user swipes to the screen.

#### Scenario: Swiping to app drawer
- **WHEN** the user swipes to the App Drawer screen (index 2)
- **THEN** the search EditText SHALL receive focus
- **AND** the soft keyboard SHALL appear automatically

#### Scenario: Leaving app drawer
- **WHEN** the user swipes away from the App Drawer screen
- **THEN** the soft keyboard SHALL be hidden

### Requirement: Overlay permission on first launch
The overlay (SYSTEM_ALERT_WINDOW) permission SHALL be requested during first launch.

#### Scenario: First launch permission sequence
- **WHEN** the app launches for the first time
- **THEN** the home launcher dialog SHALL appear first
- **AND** the overlay permission settings SHALL be shown immediately after

#### Scenario: Already granted
- **WHEN** the overlay permission is already granted
- **THEN** no overlay permission prompt SHALL be shown
