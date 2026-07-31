## 1. Classification Core

- [x] 1.1 Create `ClassificationResult.kt` — enum with `PRODUCTIVE`, `UNPRODUCTIVE`, `INVALID` in `com.autonomy.launcher.llm` package
- [x] 1.2 Create `IntentClassifier.kt` — interface with `suspend fun classify(text: String): ClassificationResult`
- [x] 1.3 Create `FakeClassifier.kt` — keyword-based implementation with unproductive list (instagram, tiktok, reddit, youtube, twitter, snapchat, game, scroll, reels, memes), productive list (email, work, bank, calendar, call, maps, navigate, study, exercise, read, code, meeting), and invalid detection (<12 chars)

## 2. ViewModel Integration

- [x] 2.1 Update `LauncherViewModel.kt` — add `FakeClassifier` instance, add `suspend fun submitIntent(text: String): ClassificationResult` that classifies and transitions state (`PRODUCTIVE` → `UNLOCKED`, `UNPRODUCTIVE` → `TIMED_UNLOCK`, `INVALID` → stays `LOCKED`)

## 3. Fragment Wiring

- [x] 3.1 Update `IntentEntryFragment.kt` — replace direct `viewModel.unlock()` with `viewModel.submitIntent(text)` call in a coroutine, show result-specific feedback toast ("✓ Productive — apps unlocked", "⏱ Unproductive — 10 min timer", "✗ Try again with a clearer intention"), clear text field after classification

## 4. Verification

- [x] 4.1 Build with `./gradlew assembleDebug` — no errors
- [x] 4.2 Verify "I want to check my email" → PRODUCTIVE → apps unlock (full color)
- [x] 4.3 Verify "I want to scroll instagram" → UNPRODUCTIVE → apps unlock with TIMED_UNLOCK state
- [x] 4.4 Verify "ab" / "short inten" (too short) → INVALID → apps stay locked
- [x] 4.5 Verify "I want to do something" (no keywords) → PRODUCTIVE (benefit of the doubt)
- [x] 4.6 Verify empty text → error toast, stays locked
