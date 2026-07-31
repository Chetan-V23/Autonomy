# app-drawer Specification

## Purpose
Discover installed apps, display them alphabetically in a searchable list, and launch on tap.

## Requirements

### Requirement: App discovery
The app drawer SHALL discover all launchable applications installed on the device using PackageManager.

#### Scenario: All launchable apps are listed
- **WHEN** the user navigates to the App Drawer screen
- **THEN** the drawer SHALL display all applications that have a `MAIN/LAUNCHER` intent filter
- **AND** the Autonomy launcher itself SHALL NOT appear in the list

#### Scenario: Apps display with icon and name
- **WHEN** the app list is displayed
- **THEN** each app entry SHALL show the app's icon (loaded from PackageManager) on the left
- **AND** each app entry SHALL show the app's display label on the right

#### Scenario: Apps are sorted alphabetically
- **WHEN** the app list is displayed
- **THEN** apps SHALL be sorted alphabetically by display label (case-insensitive)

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

#### Scenario: No results
- **WHEN** the user's search text does not match any app name
- **THEN** the app list SHALL be empty (no items displayed)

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
