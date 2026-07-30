## Context

Autonomy is a greenfield Kotlin Android launcher targeting Pixel devices (API 33+). No codebase exists yet. This change establishes the foundational project structure and the minimum Android launcher registration so the app can be set as the device's default home screen.

The project will evolve incrementally through future changes: pager navigation, app drawer, LLM classification, timer services, and statistics. This skeleton must provide a clean foundation for all of those without implementing any of them.

The Stitch UI mockups (in `docs/UI/`) define a warm, earthy Material 3 design system with Nunito Sans typography. This change implements only the minimal home screen appearance from those mockups.

## Goals / Non-Goals

**Goals:**
- Create a buildable, installable Kotlin Android project
- Register the app as a selectable default launcher via HOME intent filters
- Display a minimal placeholder screen with the "What is your intention?" headline matching the Stitch design system (colors, fonts)
- Handle core launcher lifecycle events correctly (home button, back button, configuration changes, process death)
- Establish a clean project structure that supports incremental growth

**Non-Goals:**
- Multi-screen navigation (ViewPager2, fragments) — Change 2
- App discovery or drawer — Change 3
- LLM integration or intent classification — Changes 5, 8
- Timer service or floating overlays — Change 6
- Stats persistence or charts — Change 7
- Onboarding flow — Change 9
- Dark mode support — future
- Any functional input handling (the text field is visual only in this change)

## Decisions

### D1: Single Activity architecture

**Decision**: Use a single `LauncherActivity` as the launcher entry point. Future screens will be fragments inside this activity.

**Rationale**: Android launchers must declare a single activity with the HOME intent filter. A single-activity architecture with fragment navigation (ViewPager2 in Change 2) is the modern Android pattern and avoids complex multi-activity launcher lifecycle issues.

**Alternatives considered**: Multiple activities — rejected because Android's home button always returns to the activity declared with the HOME filter, making multi-activity launchers awkward.

### D2: Minimum SDK 33 (Android 13)

**Decision**: Set `minSdk = 33`.

**Rationale**: Targeting Pixel devices only. Pixel 6+ runs Android 13+, and Gemini Nano (needed in Change 8) requires API 34+ via AI Core. Setting minSdk 33 keeps us within the Pixel support window while giving us access to modern APIs. We can raise to 34 when Nano integration arrives.

**Alternatives considered**: API 31 (wider compatibility) — unnecessary since we're Pixel-only. API 34 (Nano requirement) — premature, can raise later.

### D3: Material 3 with custom Stitch theme

**Decision**: Use Material 3 (Material Design 3) components with a custom color theme extracted from the Stitch mockups.

**Rationale**: The Stitch mockups define a specific Material 3 color scheme (primary `#47583a`, surface `#fff8f5`, etc.) and Nunito Sans typography. Using Material 3 gives us the component library while the custom theme applies the Stitch visual identity.

### D4: Gradle Kotlin DSL with version catalog

**Decision**: Use `build.gradle.kts` (Kotlin DSL) with a TOML version catalog for dependency management.

**Rationale**: Modern Android convention. Version catalog centralizes dependency versions and makes future dependency additions (Room, ML Kit, etc.) clean.

### D5: Package structure

**Decision**: Use `com.autonomy.launcher` as the base package, with sub-packages organized by feature:

```
com.autonomy.launcher/
├── AutonomyApplication.kt
├── ui/
│   └── LauncherActivity.kt
└── (future: features/, data/, domain/)
```

**Rationale**: Feature-based package structure scales well as the project grows. Keeps the skeleton minimal while signaling the intended growth pattern.

## Risks / Trade-offs

- **Risk**: Launcher lifecycle is non-trivial (home button = `onNewIntent`, task affinity, single-top launch mode) → **Mitigation**: Explicitly configure `launchMode="singleTask"` and handle `onNewIntent` from the start
- **Risk**: Setting the app as default launcher on a real device makes it the permanent home screen, which can be confusing during development → **Mitigation**: Document how to revert to the default launcher in the README
- **Trade-off**: The placeholder UI includes a non-functional text field and button from the Stitch mockup. This adds visual fidelity but the input does nothing yet → Acceptable because it demonstrates the target look without adding functional complexity
