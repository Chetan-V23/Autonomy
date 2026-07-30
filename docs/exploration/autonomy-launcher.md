# Autonomy Launcher — Exploration Summary

## Vision

An Android launcher that promotes **intentional phone usage** by requiring users to declare their intent before accessing apps. A local LLM (Gemini Nano) classifies the intent as productive or unproductive, applying a time constraint on unproductive usage.

---

## Core Flow

```
Screen Unlock
     ↓
Screen 1: "What is your intention?"
     ↓
User types intent → Submit
     ↓
Gemini Nano classifies
     ↓
┌─────────────┬──────────────────┬───────────────────┐
│ Productive  │  Unproductive    │  Gibberish/Empty  │
├─────────────┼──────────────────┼───────────────────┤
│ Apps unlock │  Apps unlock     │  Apps stay LOCKED  │
│ No timer    │  + Floating      │  (greyed out)      │
│             │  10-min timer    │  "Try again"       │
│             │       ↓          │                    │
│             │  Timer expires   │                    │
│             │       ↓          │                    │
│             │  Return to       │                    │
│             │  Screen 1        │                    │
│             │  (locked state)  │                    │
└─────────────┴──────────────────┴───────────────────┘

Emergency bypass: 5-finger long tap → instant unlock (escape hatch)
```

---

## Confirmed Decisions

| # | Decision | Detail |
|---|----------|--------|
| 1 | Language | Kotlin |
| 2 | LLM | Gemini Nano via Google ML Kit (on-device) |
| 3 | Target devices | Pixel only (for now) |
| 4 | LLM Capability Level | **Level 1 — Chatbot** (pure text classification) |
| 5 | Productive result | Apps become clickable, no restrictions |
| 6 | Unproductive result | Apps become clickable + floating 10-min global timer |
| 7 | Gibberish/empty input | Apps remain locked (greyed out, unclickable) |
| 8 | Timer scope | Global — simple countdown, returns to Screen 1 at zero regardless of activity |
| 9 | Emergency bypass | 5-finger long tap anywhere → unlocks apps |
| 10 | Session lifecycle | Every screen unlock = fresh intent entry (Screen 1) |
| 11 | Quick unlock grace | Android's default behavior — quick re-unlock skips lock screen |
| 12 | Enforcement boundary | Launcher screens only — task switcher/notifications not blocked |
| 13 | Notification control V1 | Manual — user disables notifications themselves |
| 14 | Notification control V2 | Programmatic DND toggle via `NotificationManager` (future) |
| 15 | Navigation model | Horizontal swipe pager: Stats ← **Intent (home)** → App List. **No bottom nav bar — swipe only.** |
| 16 | App list layout | Alphabetical list, icon left + name right |
| 17 | App list locked state | Greyed out, unclickable |
| 18 | App list unlocked state | Full color, clickable |
| 19 | App drawer search/filter | **V1** — included from the start |
| 20 | Stats metric (display) | Phone unlocks per day |
| 21 | Stats metric (collect) | Phone unlocks, intent submissions, and unproductive judgments |
| 22 | Stats time range | Default 10 days, user-customizable |
| 23 | Stats insight cards | **Future** — "Screen time" and "Peak Hour" cards deferred from V1 |
| 24 | UI design source | Google Stitch HTML exports |
| 25 | Font | Nunito Sans |
| 26 | "Phone lock" behavior | **Not actual phone lock.** Timer expiry returns user to launcher home screen (Screen 1) in locked state. No Device Admin needed. |
| 27 | SYSTEM_ALERT_WINDOW | Requested at first launch onboarding. Required for floating timer overlay. |

---

## UI Design Analysis (from Stitch)

### Design System

- **Font**: Nunito Sans (400/600/700 weights)
- **Color palette**: Warm, earthy Material 3 scheme
  - Primary: `#47583a` (muted olive green)
  - Primary Container: `#5f7151`
  - Surface: `#fff8f5` (warm white)
  - Surface Dim: `#eed5c8` (warm beige — used as body background)
  - On Surface: `#261911` (dark brown)
  - Secondary Container: `#f2ddba` (warm tan)
  - Outline Variant: `#c5c8bd` (soft grey-green)
- **Overall feel**: Calm, zen-like, non-stimulating — aligns with the "intentionality" philosophy

### Screen 1 — Intent Entry (Home)

Reference: `docs/UI/stitch_mindful_intent_gate/autonomy_home_with_stats_navigation/code.html`

![Screen 1 — Intent Entry](home_screen_1785435617049.png)

- **Header**: "Autonomy" with spa icon (left) + help icon (right)
- **Center content**: Large "What is your intention?" headline with subtle breathing animation
- **Input**: Full-width text field with "I want to..." placeholder
- **Submit button**: Full-width, olive green (`#5f7151`), light text
- **Info bar**: "Unlocks today: 12" + "Timer remains active across all applications"
- **Timer pill**: Floating bottom-right, shows "10:00" with "SYSTEM" badge
- **Bottom nav**: Removed in final design — swipe only

### Screen 2 — App Drawer

Reference: `docs/UI/stitch_mindful_intent_gate/app_drawer/code.html`

![Screen 2 — App Drawer](app_drawer_1785435626350.png)

- **Header**: "Autonomy" with search icon
- **Filter bar**: "Filter apps..." text input with search icon — **included in V1**
- **App list**: Vertical list with icon (48x48 in rounded container) + app name, alphabetically sorted
- **Dividers**: Thin horizontal lines between items
- **Bottom nav**: Removed in final design — swipe only

> **Note:** The Stitch mockup uses Material Symbols (generic icons) as placeholders. In the real implementation, these will be replaced with actual app icons from `PackageManager`.

### Screen 3 — Usage Statistics

Reference: `docs/UI/stitch_mindful_intent_gate/usage_statistics/code.html`

![Screen 3 — Statistics](usage_stats_1785435636316.png)

- **Header**: "Statistics" (no back arrow in swipe pager — just swipe right to return)
- **Dropdown**: "Last 10 Days" filter (right-aligned)
- **Chart**: "Unlocks per day" bar chart, animated on load
- **Summary card**: "Daily Average: N unlocks" + "Total this period: N"
- **Insights grid**: **Deferred to future** — "Screen time" and "Peak Hour" cards not in V1
- **Bottom nav**: Removed in final design — swipe only

---

## Architecture Sketch

```
┌──────────────────────────────────────────────────────┐
│                  ANDROID LAUNCHER                     │
│                                                       │
│  LauncherActivity                                     │
│  ├── ViewPager2 (horizontal swipe, no bottom nav)     │
│  │   ├── StatsFragment (Screen 3)                     │
│  │   ├── IntentEntryFragment (Screen 1) ← home page   │
│  │   └── AppDrawerFragment (Screen 2)                 │
│  │                                                    │
│  ├── LauncherState (Locked / Unlocked / TimedUnlock)  │
│  │                                                    │
│  └── FloatingTimerOverlay (SYSTEM_ALERT_WINDOW)       │
│                                                       │
├───────────────────────────────────────────────────────┤
│  LLM Layer                                            │
│  ├── IntentClassifier (interface)                     │
│  │   ├── GeminiNanoClassifier (real)                  │
│  │   └── FakeClassifier (dev/test)                    │
│  └── ClassificationResult                             │
│      { PRODUCTIVE | UNPRODUCTIVE | INVALID }          │
│                                                       │
├───────────────────────────────────────────────────────┤
│  Data Layer                                           │
│  ├── UsageEventRepository                             │
│  │   ├── Room DB                                      │
│  │   └── UsageEvent (unlock / submission / judgment)  │
│  └── AppRepository                                    │
│      └── PackageManager queries                       │
│                                                       │
├───────────────────────────────────────────────────────┤
│  System Services                                      │
│  ├── TimerService (foreground service)                │
│  ├── HomeBringer (bring launcher to foreground)       │
│  └── EmergencyUnlockDetector (5-finger gesture)       │
└──────────────────────────────────────────────────────┘
```

---

## Key Android Permissions Required

| Permission | Purpose | Type | When |
|------------|---------|------|------|
| `HOME` category intent filter | Register as launcher | Manifest | User selects in Settings |
| `SYSTEM_ALERT_WINDOW` | Floating timer overlay | Special | First launch onboarding |
| `QUERY_ALL_PACKAGES` | Discover installed apps | Manifest | Auto-granted |
| `FOREGROUND_SERVICE` | Keep timer running in background | Normal | Auto-granted |

---

## Deferred Decisions

### 1. Productive / Unproductive Examples List
Examples for the LLM prompt — critical for Gemini Nano's classification quality. To define later:
- What counts as productive (work email, banking, navigation, calendar, etc.)
- What counts as unproductive (social media scrolling, games, etc.)
- Edge cases (YouTube — learning vs. entertainment?)

### 2. LLM Guardrails
To think about later:
- Prompt injection resistance
- Response format enforcement
- Fallback behavior for unexpected responses
- Timeout handling

---

## Suggested Incremental Build Order

Following the project's incremental development principles:

```
Change 1: Launcher skeleton
  → Kotlin project, LauncherActivity, HOME intent filter
  → Can be set as default launcher, shows empty screen

Change 2: Three-screen pager
  → ViewPager2 with three fragments
  → Swipe between screens (no bottom nav)

Change 3: App discovery & drawer
  → Query PackageManager for installed apps
  → Alphabetical list with icons + names
  → Search/filter bar
  → App launching on tap

Change 4: Launcher state & locking
  → Locked/Unlocked state machine
  → Greyed-out app list when locked
  → 5-finger emergency unlock gesture

Change 5: LLM abstraction + fake classifier
  → IntentClassifier interface
  → FakeClassifier (keyword-based: "instagram" → unproductive)
  → Intent entry screen wired to classifier
  → State transitions based on result

Change 6: Timer service & return-to-home
  → Foreground service with countdown
  → Floating overlay (SYSTEM_ALERT_WINDOW)
  → On expiry: bring launcher to foreground, reset to locked state

Change 7: Stats persistence & display
  → Room DB for usage events
  → Record unlocks, submissions, judgments
  → Bar chart on Stats screen
  → Summary card (daily average, total)

Change 8: Real Gemini Nano integration
  → Replace FakeClassifier with GeminiNanoClassifier
  → ML Kit integration
  → Prompt engineering with examples
  → Structured output parsing

Change 9: Polish & guardrails
  → LLM guardrails
  → Edge case handling
  → UI polish matching Stitch designs
  → Onboarding flow (SYSTEM_ALERT_WINDOW permission)
```
