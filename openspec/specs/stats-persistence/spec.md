# stats-persistence Specification

## Purpose
TBD - created by archiving change stats-persistence. Update Purpose after archive.
## Requirements
### Requirement: Usage event persistence
The application SHALL persist usage events in a local Room database.

#### Scenario: Database stores usage events
- **WHEN** a usage event occurs
- **THEN** it SHALL be stored in the `usage_events` table with an auto-generated ID, event type, and timestamp

#### Scenario: Event types
- **WHEN** usage events are recorded
- **THEN** the following event types SHALL be supported: `UNLOCK` (apps became accessible), `SUBMISSION` (user submitted an intention), `UNPRODUCTIVE_JUDGMENT` (classifier returned unproductive)

### Requirement: Event recording
The application SHALL record usage events at key points in the intent-to-state pipeline.

#### Scenario: Submission event recorded
- **WHEN** the user submits an intention (any non-empty text)
- **THEN** a `SUBMISSION` event SHALL be recorded with the current timestamp

#### Scenario: Unlock event recorded
- **WHEN** the classifier returns `PRODUCTIVE` or `UNPRODUCTIVE` (apps become accessible)
- **THEN** an `UNLOCK` event SHALL be recorded with the current timestamp

#### Scenario: Unproductive judgment event recorded
- **WHEN** the classifier returns `UNPRODUCTIVE`
- **THEN** an `UNPRODUCTIVE_JUDGMENT` event SHALL be recorded with the current timestamp

### Requirement: Stats display — bar chart
The Stats screen SHALL display an "Unlocks per day" bar chart.

#### Scenario: Bar chart shows daily unlock counts
- **WHEN** the user navigates to the Stats screen
- **THEN** a bar chart SHALL be displayed showing the number of unlocks per day for the selected time range

#### Scenario: Bar chart default time range
- **WHEN** the Stats screen is displayed
- **THEN** the default time range SHALL be the last 10 days

#### Scenario: No data state
- **WHEN** there are no usage events in the selected time range
- **THEN** the chart area SHALL display a "No data yet" message

### Requirement: Stats display — summary card
The Stats screen SHALL display a summary card with aggregate statistics.

#### Scenario: Daily average shown
- **WHEN** the Stats screen is displayed
- **THEN** the summary card SHALL show "Daily Average: N unlocks" where N is the mean daily unlock count for the selected period

#### Scenario: Total shown
- **WHEN** the Stats screen is displayed
- **THEN** the summary card SHALL show "Total this period: N" where N is the total unlock count for the selected period

### Requirement: Stats visual design
The Stats screen SHALL follow the Stitch design language.

#### Scenario: Layout matches Stitch mockup
- **WHEN** the Stats screen is displayed
- **THEN** the header SHALL display "Statistics"
- **AND** a "Last 10 Days" dropdown/label SHALL appear right-aligned
- **AND** the background SHALL use the Stitch surface-dim color (`#eed5c8`)
- **AND** the bar chart bars SHALL use the Stitch primary color (`#47583a`)

