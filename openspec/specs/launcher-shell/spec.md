# launcher-shell Specification

## Purpose
TBD - created by archiving change launcher-skeleton. Update Purpose after archive.
## Requirements
### Requirement: Launcher registration
The application SHALL declare an Activity with the `android.intent.category.HOME` and `android.intent.category.DEFAULT` intent filters so that Android presents it as a selectable default launcher.

#### Scenario: App appears in launcher selection
- **WHEN** the user navigates to Settings > Default apps > Home app
- **THEN** "Autonomy" SHALL appear in the list of available launchers

#### Scenario: App is set as default launcher
- **WHEN** the user selects "Autonomy" as the default home app
- **AND** the user presses the home button
- **THEN** the LauncherActivity SHALL be displayed

### Requirement: Default launcher dialog
The application SHALL properly show the system dialog to set itself as the default home launcher.

#### Scenario: First launch shows dialog
- **WHEN** the application launches for the first time
- **AND** it is not the default launcher
- **THEN** the system role selection dialog SHALL be displayed to the user

#### Scenario: Dialog uses Activity Result API
- **WHEN** the default launcher dialog is triggered
- **THEN** it SHALL use `registerForActivityResult` with `ActivityResultContracts.StartActivityForResult`
- **AND** the system dialog SHALL appear correctly

### Requirement: Overlay permission on first launch
The overlay (SYSTEM_ALERT_WINDOW) permission SHALL be requested during first launch.

#### Scenario: First launch permission sequence
- **WHEN** the app launches for the first time
- **THEN** the home launcher dialog SHALL appear first
- **AND** the overlay permission settings SHALL be shown immediately after

#### Scenario: Already granted
- **WHEN** the overlay permission is already granted
- **THEN** no overlay permission prompt SHALL be shown

### Requirement: Launcher lifecycle handling
The LauncherActivity SHALL handle standard Android launcher lifecycle events without crashing or losing state.

#### Scenario: Home button pressed while launcher is visible
- **WHEN** the user presses the home button while LauncherActivity is already in the foreground
- **THEN** the activity SHALL remain in the foreground without restarting
- **AND** the ViewPager2 SHALL navigate to the IntentEntryFragment (index 1)

#### Scenario: Home button pressed from another app
- **WHEN** the user is in another application and presses the home button
- **THEN** the LauncherActivity SHALL be brought to the foreground via `onNewIntent`
- **AND** the ViewPager2 SHALL navigate to the IntentEntryFragment (index 1)

#### Scenario: Back button pressed on launcher
- **WHEN** the user presses the back button while on the launcher home screen
- **THEN** the launcher SHALL NOT navigate away or close (it is the home screen)

#### Scenario: Configuration change
- **WHEN** the device undergoes a configuration change (e.g., screen rotation)
- **THEN** the launcher SHALL survive the configuration change without crashing

#### Scenario: Process death and recreation
- **WHEN** the system kills the launcher process and the user returns
- **THEN** the launcher SHALL recreate and display the home screen

### Requirement: Minimal home screen display
The LauncherActivity SHALL host a ViewPager2 that contains the home screen content within the IntentEntryFragment, rather than rendering it directly in the activity layout.

#### Scenario: Home screen content
- **WHEN** the launcher is displayed
- **THEN** the IntentEntryFragment SHALL show the "Autonomy" app name with a spa icon in the header
- **AND** the fragment SHALL display the headline "What is your intention?"
- **AND** the fragment SHALL show a text input field with placeholder "I want to..."
- **AND** the fragment SHALL show a "Submit" button

#### Scenario: Visual design
- **WHEN** the home screen is displayed
- **THEN** the background color SHALL use the Stitch surface-dim color (`#eed5c8`)
- **AND** the primary color SHALL be `#47583a`
- **AND** the typography SHALL use Nunito Sans font family

### Requirement: Project builds and installs
The Android project SHALL build successfully and produce an installable APK.

#### Scenario: Clean build
- **WHEN** the developer runs `./gradlew assembleDebug`
- **THEN** the build SHALL complete without errors
- **AND** an APK SHALL be produced in the build output directory

#### Scenario: Install on Pixel device
- **WHEN** the developer runs `adb install` with the debug APK on a Pixel device running Android 13+
- **THEN** the application SHALL install successfully

