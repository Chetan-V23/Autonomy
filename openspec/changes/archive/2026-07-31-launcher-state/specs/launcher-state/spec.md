## ADDED Requirements

### Requirement: Launcher state machine
The launcher SHALL maintain a state machine with three states: `LOCKED`, `UNLOCKED`, and `TIMED_UNLOCK`.

#### Scenario: Initial state is LOCKED
- **WHEN** the launcher activity is created
- **THEN** the launcher state SHALL be `LOCKED`

#### Scenario: Home button resets to LOCKED
- **WHEN** the user presses the home button (triggering `onNewIntent`)
- **THEN** the launcher state SHALL be reset to `LOCKED`
- **AND** the ViewPager2 SHALL navigate to the Intent Entry screen

#### Scenario: Submit with non-empty text unlocks
- **WHEN** the launcher state is `LOCKED`
- **AND** the user submits a non-empty intention text
- **THEN** the launcher state SHALL transition to `UNLOCKED`

#### Scenario: Submit with empty text stays locked
- **WHEN** the launcher state is `LOCKED`
- **AND** the user submits empty or whitespace-only text
- **THEN** the launcher state SHALL remain `LOCKED`
- **AND** the user SHALL see an error message

### Requirement: App drawer locked appearance
When the launcher state is `LOCKED`, the app drawer SHALL display apps in a disabled, greyed-out state.

#### Scenario: Apps greyed out when locked
- **WHEN** the launcher state is `LOCKED`
- **AND** the user navigates to the App Drawer screen
- **THEN** all app items SHALL be displayed with reduced opacity (greyed out)
- **AND** all app items SHALL NOT respond to tap events

#### Scenario: Apps fully visible when unlocked
- **WHEN** the launcher state is `UNLOCKED` or `TIMED_UNLOCK`
- **AND** the user navigates to the App Drawer screen
- **THEN** all app items SHALL be displayed at full opacity
- **AND** all app items SHALL respond to tap events (launching the app)

#### Scenario: Dynamic transition from locked to unlocked
- **WHEN** the user is viewing the App Drawer in `LOCKED` state
- **AND** the launcher state transitions to `UNLOCKED`
- **THEN** the app items SHALL immediately update to full opacity and become clickable

### Requirement: Emergency unlock bypass
The launcher SHALL provide a 5-finger long tap gesture as an emergency bypass to unlock apps.

#### Scenario: 5-finger long tap unlocks
- **WHEN** the user places 5 or more fingers on the screen simultaneously
- **AND** holds them for at least 1 second
- **THEN** the launcher state SHALL transition to `UNLOCKED`
- **AND** the user SHALL receive brief visual/haptic feedback confirming the unlock

#### Scenario: Fewer than 5 fingers does not trigger
- **WHEN** the user places fewer than 5 fingers on the screen
- **THEN** the emergency bypass SHALL NOT be triggered

#### Scenario: Emergency unlock works on any screen
- **WHEN** the user performs the 5-finger long tap on any launcher screen (Stats, Intent Entry, or App Drawer)
- **THEN** the emergency bypass SHALL be triggered

### Requirement: Shared state across fragments
The launcher state SHALL be shared across all fragments using a ViewModel scoped to the activity.

#### Scenario: State survives configuration change
- **WHEN** the device undergoes a configuration change (e.g., rotation)
- **THEN** the launcher state SHALL be preserved

#### Scenario: All fragments observe the same state
- **WHEN** the launcher state changes
- **THEN** all active fragments SHALL observe the updated state
