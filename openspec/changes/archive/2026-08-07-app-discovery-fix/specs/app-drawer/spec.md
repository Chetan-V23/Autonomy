## MODIFIED Requirements

### Requirement: App discovery across all user profiles
The app drawer SHALL display apps from all user profiles, including the work profile.

#### Scenario: Personal and work apps listed together
- **WHEN** the user navigates to the App Drawer
- **THEN** apps from the personal profile AND the work profile (if present) SHALL be displayed in a single sorted list

#### Scenario: Work profile apps are badged
- **WHEN** an app belongs to the work profile
- **THEN** its icon SHALL display the standard work badge overlay (briefcase icon)

#### Scenario: Self-exclusion
- **WHEN** the app list is loaded
- **THEN** the Autonomy launcher's own entry SHALL be excluded from the list

#### Scenario: Duplicate apps across profiles
- **WHEN** the same app is installed in both personal and work profiles
- **THEN** both instances SHALL appear in the list (distinguished by the work badge)

### Requirement: Dynamic app list updates
The app drawer SHALL automatically update when apps are installed, uninstalled, enabled, or disabled.

#### Scenario: New app installed
- **WHEN** a new app is installed (on any profile)
- **THEN** the app drawer SHALL refresh and include the new app without requiring a launcher restart

#### Scenario: App uninstalled
- **WHEN** an app is uninstalled (on any profile)
- **THEN** the app drawer SHALL refresh and remove the uninstalled app

#### Scenario: App enabled/disabled
- **WHEN** an app is enabled or disabled
- **THEN** the app drawer SHALL refresh accordingly

#### Scenario: Bulk updates debounced
- **WHEN** multiple package changes occur in rapid succession (e.g., Play Store updates)
- **THEN** the app list refresh SHALL be debounced to avoid redundant reloads

### Requirement: Cross-profile app launching
The app drawer SHALL correctly launch apps from any user profile.

#### Scenario: Launch personal app
- **WHEN** the user taps a personal profile app
- **THEN** the app SHALL be launched via `LauncherApps.startMainActivity()` with the correct user handle

#### Scenario: Launch work profile app
- **WHEN** the user taps a work profile app
- **THEN** the app SHALL be launched via `LauncherApps.startMainActivity()` with the work profile user handle
- **AND** the app SHALL open correctly in the work profile context

#### Scenario: Launch failure
- **WHEN** the app cannot be launched (e.g., profile disabled, app uninstalled mid-navigation)
- **THEN** a brief error message SHALL be shown
- **AND** the app drawer SHALL NOT crash
