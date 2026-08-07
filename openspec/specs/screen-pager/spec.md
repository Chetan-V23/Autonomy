# screen-pager Specification

## Purpose
Horizontal swipe navigation between three launcher screens using ViewPager2 and fragments.
## Requirements
### Requirement: Three-screen horizontal pager
The launcher SHALL provide three screens navigable via horizontal swipe using ViewPager2.

#### Scenario: Pager displays three screens
- **WHEN** the launcher is displayed
- **THEN** the launcher SHALL host exactly three swipeable screens: Stats (index 0), Intent Entry (index 1), and App Drawer (index 2)

#### Scenario: Swipe right from Intent Entry to App Drawer
- **WHEN** the user is on the Intent Entry screen
- **AND** the user swipes left (content moves left, revealing the next page)
- **THEN** the App Drawer screen SHALL be displayed

#### Scenario: Swipe left from Intent Entry to Stats
- **WHEN** the user is on the Intent Entry screen
- **AND** the user swipes right (content moves right, revealing the previous page)
- **THEN** the Stats screen SHALL be displayed

#### Scenario: No swipe beyond boundaries
- **WHEN** the user is on the Stats screen and swipes right
- **THEN** the pager SHALL NOT scroll further (Stats is the leftmost screen)

### Requirement: Intent Entry is the default home page
The ViewPager2 SHALL start on the Intent Entry screen (index 1) on every fresh launch.

#### Scenario: Fresh launch lands on Intent Entry
- **WHEN** the launcher activity is created for the first time
- **THEN** the ViewPager2 SHALL display the Intent Entry screen (index 1)

#### Scenario: Home button resets to Intent Entry
- **WHEN** the user is on the Stats or App Drawer screen
- **AND** the user presses the home button
- **THEN** the ViewPager2 SHALL navigate back to the Intent Entry screen (index 1)

### Requirement: Status bar inset handling
All three fragment layouts SHALL respect the system status bar height and not place content underneath it.

#### Scenario: Content below status bar
- **WHEN** any of the three launcher screens is displayed (Stats, Intent Entry, App Drawer)
- **THEN** the top content (headers, icons) SHALL appear below the system status bar
- **AND** the content SHALL NOT be obscured by the notification bar

#### Scenario: Dynamic inset calculation
- **WHEN** the status bar height varies by device or orientation
- **THEN** the padding SHALL adjust dynamically based on the actual system window insets


