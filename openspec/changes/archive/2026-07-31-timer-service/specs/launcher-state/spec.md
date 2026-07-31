## MODIFIED Requirements

### Requirement: Launcher state machine
The launcher state machine SHALL coordinate with the timer service for `TIMED_UNLOCK` state.

#### Scenario: TIMED_UNLOCK starts timer
- **WHEN** the launcher state transitions to `TIMED_UNLOCK`
- **THEN** the timer service SHALL be started with a 10-minute countdown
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
