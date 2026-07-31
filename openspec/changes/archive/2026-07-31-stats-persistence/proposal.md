## Why

The Stats screen (index 0) is currently a placeholder. Users need to see their usage patterns — how many times they unlock the phone, how many intentions they submit, and how many are judged unproductive. This data motivates behavioral change, which is the core Autonomy value proposition. The app currently has no persistence layer; all state is in-memory and lost on restart.

## What Changes

- Add Room database with a `UsageEvent` entity to persist usage events (unlock, submission, unproductive judgment)
- Create `UsageEventRepository` for inserting events and querying aggregated stats
- Record events at key points: intent submission, classification result
- Replace the placeholder `StatsFragment` with a functional screen showing:
  - "Unlocks per day" bar chart (custom Canvas-drawn, no external charting library)
  - "Last 10 Days" dropdown filter (hardcoded for V1)
  - Summary card: "Daily Average: N unlocks" + "Total this period: N"
- Wire the fragment to load stats from Room and display them

## Capabilities

### New Capabilities

- `stats-persistence`: Room database for persisting usage events (unlocks, submissions, unproductive judgments) with aggregated queries for the stats display

### Modified Capabilities

- `screen-pager`: The placeholder Stats screen requirement is replaced with a functional stats display

## Impact

- **New files**: `UsageEvent.kt` (Room entity), `UsageEventDao.kt` (DAO with aggregation queries), `AutonomyDatabase.kt` (Room database), `UsageEventRepository.kt` (repository), `StatsViewModel.kt` (for the stats fragment), `BarChartView.kt` (custom View for the bar chart)
- **Modified files**: `StatsFragment.kt` (from placeholder to functional), `fragment_stats.xml` (from placeholder to chart + summary), `IntentEntryFragment.kt` (record submission events), `LauncherViewModel.kt` (record events on state transitions)
- **Dependencies**: `androidx.room:room-runtime`, `androidx.room:room-ktx`, `androidx.room:room-compiler` (KSP annotation processor)
