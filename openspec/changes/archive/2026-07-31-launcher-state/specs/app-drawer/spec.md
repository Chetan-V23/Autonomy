## MODIFIED Requirements

### Requirement: App launching
The app drawer SHALL launch applications when the user taps on them, but only when the launcher is in an unlocked state.

#### Scenario: Tap launches app when unlocked
- **WHEN** the launcher state is `UNLOCKED` or `TIMED_UNLOCK`
- **AND** the user taps on an app entry in the drawer
- **THEN** the app SHALL be launched using its launch intent from PackageManager

#### Scenario: Tap does nothing when locked
- **WHEN** the launcher state is `LOCKED`
- **AND** the user taps on an app entry in the drawer
- **THEN** nothing SHALL happen (tap is ignored)

#### Scenario: Launch intent unavailable
- **WHEN** the user taps on an app whose launch intent is no longer available (e.g., recently uninstalled)
- **THEN** the drawer SHALL display a brief error message (Toast)
- **AND** the drawer SHALL NOT crash
