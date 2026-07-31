# timer-service Specification

## Purpose
A foreground countdown timer service with floating overlay that enforces the 10-minute unproductive usage limit.

## Requirements

### Requirement: Foreground countdown timer
The application SHALL run a foreground service that counts down from 10 minutes when the launcher enters `TIMED_UNLOCK` state.

#### Scenario: Timer starts on TIMED_UNLOCK
- **WHEN** the launcher state transitions to `TIMED_UNLOCK`
- **THEN** the timer service SHALL start a 10-minute countdown

#### Scenario: Timer ticks every second
- **WHEN** the timer is running
- **THEN** the remaining time SHALL be updated every second

#### Scenario: Timer expiry returns to launcher
- **WHEN** the timer reaches zero
- **THEN** the launcher activity SHALL be brought to the foreground
- **AND** the launcher state SHALL be reset to `LOCKED`
- **AND** the ViewPager2 SHALL navigate to the Intent Entry screen

#### Scenario: Timer stops on LOCKED
- **WHEN** the launcher state transitions to `LOCKED` (home button, timer expiry, or emergency unlock followed by re-lock)
- **THEN** the timer service SHALL stop and release resources

#### Scenario: Timer notification
- **WHEN** the timer service is running
- **THEN** a persistent foreground notification SHALL be displayed showing remaining time

### Requirement: Floating timer overlay
The application SHALL display a floating overlay showing the remaining timer, visible over all applications.

#### Scenario: Overlay appears on timer start
- **WHEN** the timer service starts
- **AND** the `SYSTEM_ALERT_WINDOW` permission is granted
- **THEN** a floating timer pill SHALL appear at the bottom-right corner of the screen

#### Scenario: Overlay updates every second
- **WHEN** the timer is running
- **THEN** the overlay SHALL display the remaining time in "MM:SS" format, updating every second

#### Scenario: Overlay removed on timer stop
- **WHEN** the timer service stops
- **THEN** the floating overlay SHALL be removed from the screen

#### Scenario: Overlay does not block interaction
- **WHEN** the overlay is displayed
- **THEN** it SHALL NOT intercept touch events on the underlying application
- **AND** it SHALL NOT take focus from the current application

#### Scenario: Overlay without permission
- **WHEN** the timer service starts
- **AND** the `SYSTEM_ALERT_WINDOW` permission is NOT granted
- **THEN** the timer SHALL still run (visible only in the notification)
- **AND** the floating overlay SHALL NOT be displayed

### Requirement: SYSTEM_ALERT_WINDOW permission request
The application SHALL request the `SYSTEM_ALERT_WINDOW` permission when the timer overlay is needed.

#### Scenario: Permission not granted triggers request
- **WHEN** the launcher needs to show the timer overlay
- **AND** `SYSTEM_ALERT_WINDOW` is not granted
- **THEN** the application SHALL open the system settings page for overlay permission

### Requirement: Timer-related permissions
The application SHALL declare the necessary permissions for the timer service.

#### Scenario: Manifest permissions
- **WHEN** the application is built
- **THEN** the manifest SHALL include `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, `SYSTEM_ALERT_WINDOW`, and `POST_NOTIFICATIONS` permissions
- **AND** the manifest SHALL declare the `TimerService` as a foreground service
