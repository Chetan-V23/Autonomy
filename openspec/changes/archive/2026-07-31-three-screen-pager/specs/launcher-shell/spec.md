## MODIFIED Requirements

### Requirement: Minimal home screen display
The LauncherActivity SHALL host a ViewPager2 that contains the home screen content within the IntentEntryFragment, rather than rendering it directly in the activity layout.

#### Scenario: Home screen content
- **WHEN** the launcher is displayed
- **THEN** the IntentEntryFragment SHALL show the "Autonomy" app name with a spa icon in the header
- **AND** the fragment SHALL display the headline "What is your intention?"
- **AND** the fragment SHALL show a text input field with placeholder "I want to..."
- **AND** the fragment SHALL show a "Submit" button

#### Scenario: Visual design
- **WHEN** the home screen is displayed
- **THEN** the background color SHALL use the Stitch surface-dim color (`#eed5c8`)
- **AND** the primary color SHALL be `#47583a`
- **AND** the typography SHALL use Nunito Sans font family

### Requirement: Launcher lifecycle handling
The LauncherActivity SHALL handle standard Android launcher lifecycle events without crashing or losing state.

#### Scenario: Home button pressed while launcher is visible
- **WHEN** the user presses the home button while LauncherActivity is already in the foreground
- **THEN** the activity SHALL remain in the foreground without restarting
- **AND** the ViewPager2 SHALL navigate to the IntentEntryFragment (index 1)

#### Scenario: Home button pressed from another app
- **WHEN** the user is in another application and presses the home button
- **THEN** the LauncherActivity SHALL be brought to the foreground via `onNewIntent`
- **AND** the ViewPager2 SHALL navigate to the IntentEntryFragment (index 1)

#### Scenario: Back button pressed on launcher
- **WHEN** the user presses the back button while on the launcher home screen
- **THEN** the launcher SHALL NOT navigate away or close (it is the home screen)

#### Scenario: Configuration change
- **WHEN** the device undergoes a configuration change (e.g., screen rotation)
- **THEN** the launcher SHALL survive the configuration change without crashing

#### Scenario: Process death and recreation
- **WHEN** the system kills the launcher process and the user returns
- **THEN** the launcher SHALL recreate and display the home screen
