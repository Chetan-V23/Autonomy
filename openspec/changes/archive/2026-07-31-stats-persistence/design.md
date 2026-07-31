## Context

The Autonomy launcher tracks user intent through a classify → state transition pipeline. The Stats screen (left-most in the pager) is a placeholder. The Stitch mockup shows an "Unlocks per day" bar chart, a "Last 10 Days" dropdown, and a summary card with daily average and total. The app has no persistence — all data is lost on process death.

Confirmed decisions: display metric is "phone unlocks per day" (Decision #20), collected metrics include unlocks, intent submissions, and unproductive judgments (Decision #21), default time range is 10 days (Decision #22), insight cards are deferred (Decision #23).

## Goals / Non-Goals

**Goals:**
- Room database with `UsageEvent` entity recording timestamped events
- Record three event types: `UNLOCK` (intent submitted), `SUBMISSION` (any submission), `UNPRODUCTIVE_JUDGMENT` (classifier returned UNPRODUCTIVE)
- DAO with queries: count events by type grouped by day, total counts for a date range
- Functional Stats screen with bar chart, time range filter, and summary card
- Custom `BarChartView` drawn via Canvas (no external library)
- Stats update when the fragment resumes (fresh data each time user swipes to stats)

**Non-Goals:**
- Insight cards ("Screen time", "Peak Hour") — deferred per Decision #23
- User-customizable time range beyond the dropdown — V2
- Real-time live updates to the chart while on another screen
- Export or share stats
- Tracking actual screen-on time or app usage duration

## Decisions

### D1: Room with a single UsageEvent entity

**Decision**: One table `usage_events` with columns: `id` (auto PK), `type` (enum: UNLOCK, SUBMISSION, UNPRODUCTIVE_JUDGMENT), `timestamp` (Long, epoch millis).

**Rationale**: Simple and sufficient. One table with a type column is easier to query than multiple tables. The timestamp enables grouping by day for the bar chart. No foreign keys or relations needed.

**Alternatives considered**: Separate tables per event type — more complex schema for no benefit at this scale.

### D2: KSP for Room annotation processing

**Decision**: Use KSP (`com.google.devtools.ksp`) plugin for Room's annotation processor instead of KAPT.

**Rationale**: KSP is faster than KAPT and is the recommended approach for Kotlin projects. Room fully supports KSP. This requires adding the KSP Gradle plugin and `ksp(libs.room.compiler)` dependency.

### D3: Custom BarChartView via Canvas

**Decision**: Create a custom `View` subclass that draws the bar chart using `Canvas.drawRect()` and `Canvas.drawText()`. No external charting library (MPAndroidChart, etc.).

**Rationale**: The chart is simple — just vertical bars for daily unlock counts over 10 days, with day labels on the x-axis and count labels on the y-axis. A custom view avoids a heavy dependency for a trivial visualization. The Stitch design shows a clean, minimal chart that's easy to replicate with Canvas primitives.

### D4: Event recording points

**Decision**: Record events at these points:
- `SUBMISSION`: In `LauncherViewModel.submitIntent()` after any classification call (regardless of result)
- `UNLOCK`: In `LauncherViewModel.submitIntent()` when result is `PRODUCTIVE` or `UNPRODUCTIVE` (i.e., apps become accessible)
- `UNPRODUCTIVE_JUDGMENT`: In `LauncherViewModel.submitIntent()` when result is `UNPRODUCTIVE`

**Rationale**: The ViewModel is the single place where classification happens and state transitions occur. Recording events here keeps the logic centralized. The repository insert is a suspend call on `Dispatchers.IO`, so it doesn't block the main thread.

### D5: StatsViewModel for the stats fragment

**Decision**: Create a `StatsViewModel` that loads aggregated stats from the repository and exposes them as `StateFlow`. The `StatsFragment` observes this flow and updates the UI.

**Rationale**: Separates data loading from the fragment. The ViewModel can compute daily averages and totals from the raw DAO queries. The fragment just binds data to the chart and summary card.

### D6: Database access via Application context

**Decision**: Build the Room database singleton in `AutonomyApplication` and expose it as a property. ViewModels access it via `application` context.

**Rationale**: Standard Android pattern. The database must be a singleton to avoid multiple instances. Using `AutonomyApplication` as the holder avoids dependency injection complexity for V1.

## Risks / Trade-offs

- **Risk**: KSP plugin adds build complexity and may have version conflicts with AGP 9.3.0 → **Mitigation**: Use the latest stable KSP version compatible with Kotlin 2.0.21. Fall back to KAPT if issues arise.
- **Risk**: Custom BarChartView may not handle edge cases well (zero data, very high counts) → **Mitigation**: Handle empty state with "No data yet" message. Scale bars proportionally to max count.
- **Trade-off**: No migration strategy for schema changes — `fallbackToDestructiveMigration()` is acceptable for V1 since usage data loss on updates is minor.
