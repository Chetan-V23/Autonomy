## 1. Dependencies & Project Setup

- [x] 1.1 Add `androidx.viewpager2:viewpager2` dependency to version catalog and `app/build.gradle.kts`

## 2. Fragment Layouts

- [x] 2.1 Create `fragment_intent_entry.xml` — move existing intent entry UI from `activity_launcher.xml`
- [x] 2.2 Create `fragment_stats.xml` — placeholder layout with "Statistics" title
- [x] 2.3 Create `fragment_app_drawer.xml` — placeholder layout with "Apps" title
- [x] 2.4 Replace `activity_launcher.xml` content with a single ViewPager2 container

## 3. Fragment Classes

- [x] 3.1 Create `IntentEntryFragment.kt` — inflate layout, move button click logic from LauncherActivity
- [x] 3.2 Create `StatsFragment.kt` — inflate placeholder layout
- [x] 3.3 Create `AppDrawerFragment.kt` — inflate placeholder layout

## 4. Pager Adapter

- [x] 4.1 Create `LauncherPagerAdapter.kt` — FragmentStateAdapter returning the three fragments at indices 0, 1, 2

## 5. LauncherActivity Refactor

- [x] 5.1 Set up ViewPager2 in `LauncherActivity.onCreate()` with LauncherPagerAdapter
- [x] 5.2 Set initial page to index 1 (IntentEntryFragment) without animation
- [x] 5.3 Update `onNewIntent()` to reset ViewPager2 to index 1
- [x] 5.4 Remove old direct UI setup code from LauncherActivity (button handlers, layout references)

## 6. Verification

- [x] 6.1 Build with `./gradlew assembleDebug` — no errors
- [x] 6.2 Verify pager starts on Intent Entry screen (index 1)
- [x] 6.3 Verify swipe left/right navigates between all three screens
- [x] 6.4 Verify home button resets to Intent Entry screen
