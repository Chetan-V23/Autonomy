# launcher-state Specification

## Purpose
Manage the locked and unlocked states of the launcher application, dynamically updating visible fragment states, and implementing safety bypass mechanisms (like a five-finger hold).

## Requirements

### Requirement: Launcher state machine
The launcher SHALL maintain a state machine with three states: `LOCKED`, `UNLOCKED`, and `TIMED_UNLOCK`, and coordinate with the timer service for `TIMED_UNLOCK` state.

#### Scenario: Initial state is LOCKED
- **WHEN** the launcher activity is created
- **THEN** the launcher state SHALL be `LOCKED`

#### Scenario: Home button press does not lock
- **WHEN** the user presses the home button while in UNLOCKED or TIMED_UNLOCK state
- **THEN** the launcher SHALL navigate to the intent entry screen (index 1)
- **AND** the launcher state SHALL NOT change
- **AND** apps SHALL remain accessible in the app drawer

#### Scenario: Screen off locks apps
- **WHEN** the phone screen turns off (power button or screen timeout)
- **THEN** the launcher state SHALL change to LOCKED
- **AND** all non-whitelisted apps SHALL become greyed out and non-clickable in the app drawer

#### Scenario: Timer expiry locks apps (unchanged)
- **WHEN** the unproductive session timer expires
- **THEN** the launcher state SHALL change to LOCKED
- **AND** the launcher SHALL navigate to the intent entry screen

#### Scenario: Productive classification transitions to UNLOCKED
- **WHEN** the launcher state is `LOCKED`
- **AND** the intent classifier returns `PRODUCTIVE`
- **THEN** the launcher state SHALL transition to `UNLOCKED`

#### Scenario: Unproductive classification transitions to TIMED_UNLOCK
- **WHEN** the launcher state is `LOCKED`
- **AND** the intent classifier returns `UNPRODUCTIVE`
- **THEN** the launcher state SHALL transition to `TIMED_UNLOCK`

#### Scenario: Invalid classification stays LOCKED
- **WHEN** the launcher state is `LOCKED`
- **AND** the intent classifier returns `INVALID`
- **THEN** the launcher state SHALL remain `LOCKED`

#### Scenario: Submit with empty text stays locked
- **WHEN** the launcher state is `LOCKED`
- **AND** the user submits empty or whitespace-only text
- **THEN** the launcher state SHALL remain `LOCKED`
- **AND** the user SHALL see an error message

#### Scenario: TIMED_UNLOCK starts timer
- **WHEN** the launcher state transitions to `TIMED_UNLOCK`
- **THEN** the timer service SHALL be started with a countdown based on configured duration
- **AND** the floating overlay SHALL be displayed (if permission granted)

#### Scenario: Timer expiry resets to LOCKED
- **WHEN** the timer expires
- **THEN** the launcher state SHALL transition to `LOCKED`
- **AND** the timer service and overlay SHALL be stopped

#### Scenario: LOCKED stops timer
- **WHEN** the launcher state transitions to `LOCKED` while the timer is running
- **THEN** the timer service SHALL be stopped
- **AND** the floating overlay SHALL be removed

#### Scenario: UNLOCKED does not start timer
- **WHEN** the launcher state transitions to `UNLOCKED` (productive classification or emergency bypass)
- **THEN** the timer service SHALL NOT be started

### Requirement: Timed session ends on screen off
The timed session timer SHALL be cancelled when the phone screen turns off.

#### Scenario: Screen off during timed session
- **WHEN** the user is in TIMED_UNLOCK state (unproductive session active)
- **AND** the phone screen turns off
- **THEN** the state SHALL change to LOCKED
- **AND** the timer service SHALL be stopped
- **AND** the floating timer overlay SHALL be removed

### Requirement: ViewPager navigation on home press
The launcher SHALL always navigate to the intent entry screen when the home button is pressed.

#### Scenario: Home press navigates to intent entry
- **WHEN** the user presses the home button
- **THEN** the ViewPager SHALL navigate to the intent entry screen (index 1) without animation
- **AND** this SHALL happen regardless of the current launcher state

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
