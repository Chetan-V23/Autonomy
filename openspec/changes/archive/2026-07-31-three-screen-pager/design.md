## Context

The Autonomy launcher currently has a single-screen `LauncherActivity` with the intent entry UI rendered directly in the activity's layout. The full design calls for three screens navigable by horizontal swipe: Stats (left), Intent Entry (center/home), and App Drawer (right). This change introduces the fragment-based pager architecture that all future screen content will live inside.

The existing `LauncherActivity` code (lifecycle handling, back button interception, default launcher request) remains, but the UI rendering moves into fragments.

## Goals / Non-Goals

**Goals:**
- Introduce ViewPager2 with FragmentStateAdapter to host three screens
- Extract existing intent entry UI into IntentEntryFragment
- Create placeholder StatsFragment and AppDrawerFragment
- Ensure the pager always opens to the center (IntentEntryFragment) page
- Home button / `onNewIntent` resets to the center page
- Swipe navigation between all three screens

**Non-Goals:**
- Functional app drawer (listing real apps) — Change 3
- Functional stats screen (real data, charts) — Change 7
- Locked/unlocked state affecting screens — Change 4
- Bottom navigation bar — explicitly removed per user decision
- Any LLM integration — Change 5

## Decisions

### D1: ViewPager2 with FragmentStateAdapter

**Decision**: Use `ViewPager2` with `FragmentStateAdapter` for horizontal paging.

**Rationale**: ViewPager2 is the modern replacement for ViewPager. It uses RecyclerView internally, supports RTL, and works cleanly with `FragmentStateAdapter` for lifecycle-aware fragment management. The user confirmed swipe-only navigation (no tabs, no bottom nav), which ViewPager2 handles natively.

**Alternatives considered**: BottomNavigationView + manual fragment transactions — rejected because the user explicitly said "just swiping is enough" and asked to remove the bottom nav bar.

### D2: Three-page layout with center as home

**Decision**: Pages ordered as `[StatsFragment, IntentEntryFragment, AppDrawerFragment]` (indices 0, 1, 2). The pager starts at index 1 (IntentEntryFragment).

**Rationale**: This places the intent entry screen in the center, so the user can swipe left to stats or right to the app drawer. Starting at the center page means both directions are immediately accessible. The home button resets to index 1.

### D3: Fragment package structure

**Decision**: Place fragments in `com.autonomy.launcher.ui.fragments/` and the adapter in `com.autonomy.launcher.ui.adapter/`.

**Rationale**: Keeps the `ui` package organized as the number of UI components grows. Each fragment gets its own file. The adapter is a single file managing the pager.

### D4: Move existing intent UI to fragment

**Decision**: Move the intent entry UI from `activity_launcher.xml` into `fragment_intent_entry.xml`. The activity layout becomes just a ViewPager2 container.

**Rationale**: The existing layout, views, and click handlers in LauncherActivity need to live inside the IntentEntryFragment now. The activity becomes a thin coordinator (pager setup, lifecycle, home-button reset).

## Risks / Trade-offs

- **Risk**: Fragment lifecycle is more complex than activity-only — `onCreateView` vs `onCreate`, view references becoming stale after `onDestroyView` → **Mitigation**: Use `onViewCreated` for view binding, clear references in `onDestroyView`
- **Risk**: ViewPager2 pre-creates adjacent fragments, which may cause unnecessary work for future heavy screens (app list, stats chart) → **Mitigation**: Use `offscreenPageLimit = 1` (default) which is fine for 3 pages; lazy-load heavy content in `onResume` when those screens become functional
- **Trade-off**: Placeholder screens show minimal "Coming soon" text rather than the final Stitch mockup UI → acceptable because the mockup UI requires functional data (app list, charts) which arrives in later changes
