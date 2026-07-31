## MODIFIED Requirements

### Requirement: Launcher state machine
The launcher SHALL maintain a state machine with three states: `LOCKED`, `UNLOCKED`, and `TIMED_UNLOCK`. State transitions SHALL be driven by the intent classifier result.

#### Scenario: Initial state is LOCKED
- **WHEN** the launcher activity is created
- **THEN** the launcher state SHALL be `LOCKED`

#### Scenario: Home button resets to LOCKED
- **WHEN** the user presses the home button (triggering `onNewIntent`)
- **THEN** the launcher state SHALL be reset to `LOCKED`
- **AND** the ViewPager2 SHALL navigate to the Intent Entry screen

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
