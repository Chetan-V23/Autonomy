# app-drawer Specification

## Purpose
Discover installed apps, display them alphabetically in a searchable list, and launch on tap.

## Requirements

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

#### Scenario: Apps display with icon and name
- **WHEN** the app list is displayed
- **THEN** each app entry SHALL show the app's icon on the left
- **AND** each app entry SHALL show the app's display label on the right

#### Scenario: Apps are sorted alphabetically
- **WHEN** the app list is displayed
- **THEN** apps SHALL be sorted alphabetically by display label (case-insensitive)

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

### Requirement: App launching
The app drawer SHALL launch applications when the user taps on them, but only when the launcher is in an unlocked state.

#### Scenario: Tap launches app when unlocked
- **WHEN** the launcher state is `UNLOCKED` or `TIMED_UNLOCK`
- **AND** the user taps on an app entry in the drawer
- **THEN** the app SHALL be launched via `LauncherApps.startMainActivity()` with the correct user handle

#### Scenario: Tap launches work profile app
- **WHEN** the launcher state is `UNLOCKED` or `TIMED_UNLOCK`
- **AND** the user taps a work profile app
- **THEN** the app SHALL be launched via `LauncherApps.startMainActivity()` with the work profile user handle
- **AND** the app SHALL open correctly in the work profile context

#### Scenario: Tap does nothing when locked
- **WHEN** the launcher state is `LOCKED`
- **AND** the user taps on an app entry in the drawer
- **THEN** nothing SHALL happen (tap is ignored)

#### Scenario: Launch failure
- **WHEN** the app cannot be launched (e.g., profile disabled, app uninstalled mid-navigation)
- **THEN** the drawer SHALL display a brief error message (Toast)
- **AND** the drawer SHALL NOT crash

### Requirement: App search and filtering
The app drawer SHALL provide a search bar that filters the app list in real-time.

#### Scenario: Search bar is visible
- **WHEN** the user navigates to the App Drawer screen
- **THEN** a search/filter input field with placeholder text "Filter apps..." SHALL be displayed at the top of the screen

#### Scenario: Typing filters the list
- **WHEN** the user types text in the search bar
- **THEN** the app list SHALL immediately filter to show only apps whose display label contains the search text (case-insensitive)

#### Scenario: Clearing search restores full list
- **WHEN** the user clears the search bar text
- **THEN** the full alphabetical app list SHALL be restored

#### Scenario: Search cleared on launch
- **WHEN** the user taps on an app in the drawer to launch it
- **THEN** the search filter text SHALL be cleared before the app is launched
- **AND** the app list SHALL be reset to show all apps

#### Scenario: Search cleared on return
- **WHEN** the user returns to the launcher from any app
- **THEN** the search filter text SHALL be cleared
- **AND** the app list SHALL show all installed apps

#### Scenario: No results
- **WHEN** the user's search text does not match any app name
- **THEN** the app list SHALL be empty (no items displayed)

### Requirement: App drawer keyboard auto-focus
The app drawer search bar SHALL auto-focus and show the keyboard when the user swipes to the screen.

#### Scenario: Swiping to app drawer
- **WHEN** the user swipes to the App Drawer screen (index 2)
- **THEN** the search EditText SHALL receive focus
- **AND** the soft keyboard SHALL appear automatically

#### Scenario: Leaving app drawer
- **WHEN** the user swipes away from the App Drawer screen
- **THEN** the soft keyboard SHALL be hidden

### Requirement: App drawer visual design
The app drawer SHALL follow the Stitch design language.

#### Scenario: Layout matches Stitch mockup
- **WHEN** the App Drawer screen is displayed
- **THEN** the header SHALL display "Autonomy" text
- **AND** the background color SHALL use the Stitch surface-dim color (`#eed5c8`)
- **AND** the app list items SHALL use the Stitch on-surface text color (`#261911`)
- **AND** thin horizontal dividers SHALL separate app list items

### Requirement: QUERY_ALL_PACKAGES permission
The application SHALL declare the `QUERY_ALL_PACKAGES` permission in the manifest to discover all installed apps.

#### Scenario: Permission declared
- **WHEN** the app is built
- **THEN** the `AndroidManifest.xml` SHALL include `<uses-permission android:name="android.permission.QUERY_ALL_PACKAGES" />`
