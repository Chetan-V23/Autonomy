## MODIFIED Requirements

### Requirement: Lock trigger — screen off only
The launcher SHALL lock apps only when the phone screen turns off, NOT when the home button is pressed.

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
