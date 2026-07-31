## 1. Dependencies

- [x] 1.1 Add Room dependencies (`room-runtime`, `room-ktx`) and KSP plugin (`com.google.devtools.ksp`) to version catalog and `app/build.gradle.kts`
- [x] 1.2 Add `room-compiler` as `ksp()` dependency

## 2. Database Layer

- [x] 2.1 Create `UsageEventType.kt` — enum with `UNLOCK`, `SUBMISSION`, `UNPRODUCTIVE_JUDGMENT`
- [x] 2.2 Create `UsageEvent.kt` — Room entity with `id` (auto PK), `type` (UsageEventType), `timestamp` (Long)
- [x] 2.3 Create `UsageEventDao.kt` — DAO with `insert()`, `getCountByTypeAndDateRange()`, `getDailyCountsByTypeAndDateRange()` queries
- [x] 2.4 Create `AutonomyDatabase.kt` — Room database class with `usageEventDao()`, singleton via companion `getInstance(context)`
- [x] 2.5 Create `UsageEventRepository.kt` — wrapper around DAO, provides `recordEvent()`, `getDailyUnlocks(days: Int)`, `getTotalUnlocks(days: Int)`

## 3. Event Recording

- [x] 3.1 Update `LauncherViewModel.kt` — inject `UsageEventRepository`, record `SUBMISSION` on every `submitIntent()`, record `UNLOCK` on PRODUCTIVE/UNPRODUCTIVE, record `UNPRODUCTIVE_JUDGMENT` on UNPRODUCTIVE
- [x] 3.2 Update `AutonomyApplication.kt` — expose `AutonomyDatabase` instance

## 4. Stats UI

- [x] 4.1 Create `BarChartView.kt` — custom View that draws vertical bars via Canvas, accepts `List<Pair<String, Int>>` (day label, count), scales bars proportionally, uses Stitch primary color
- [x] 4.2 Replace `fragment_stats.xml` — header ("Statistics"), "Last 10 Days" label, `BarChartView`, summary card (daily average + total)
- [x] 4.3 Create `StatsViewModel.kt` — loads daily unlock data from `UsageEventRepository`, exposes `StateFlow` with chart data and summary values
- [x] 4.4 Rewrite `StatsFragment.kt` — observe `StatsViewModel`, bind chart data to `BarChartView`, update summary card text

## 5. Verification

- [x] 5.1 Build with `./gradlew assembleDebug` — no errors
- [x] 5.2 Verify submitting intentions creates events in the database
- [x] 5.3 Verify Stats screen shows bar chart with daily unlock counts
- [x] 5.4 Verify summary card shows correct daily average and total
- [x] 5.5 Verify empty state shows "No data yet" message
