## MODIFIED Requirements

### Requirement: App drawer search filter clears on app launch
The app drawer search text SHALL be cleared when a user launches an application.

#### Scenario: Search cleared before launch
- **WHEN** the user taps on an app in the drawer to launch it
- **THEN** the search filter text SHALL be cleared before the app is launched
- **AND** the app list SHALL be reset to show all apps

#### Scenario: Search cleared on return
- **WHEN** the user returns to the launcher from any app
- **THEN** the search filter text SHALL be cleared
- **AND** the app list SHALL show all installed apps

### Requirement: Status bar inset handling
All three fragment layouts SHALL respect the system status bar height and not place content underneath it.

#### Scenario: Content below status bar
- **WHEN** any of the three launcher screens is displayed (Stats, Intent Entry, App Drawer)
- **THEN** the top content (headers, icons) SHALL appear below the system status bar
- **AND** the content SHALL NOT be obscured by the notification bar

#### Scenario: Dynamic inset calculation
- **WHEN** the status bar height varies by device or orientation
- **THEN** the padding SHALL adjust dynamically based on the actual system window insets

### Requirement: Default launcher dialog
The application SHALL properly show the system dialog to set itself as the default home launcher.

#### Scenario: First launch shows dialog
- **WHEN** the application launches for the first time
- **AND** it is not the default launcher
- **THEN** the system role selection dialog SHALL be displayed to the user

#### Scenario: Dialog uses Activity Result API
- **WHEN** the default launcher dialog is triggered
- **THEN** it SHALL use `registerForActivityResult` with `ActivityResultContracts.StartActivityForResult`
- **AND** the system dialog SHALL appear correctly
