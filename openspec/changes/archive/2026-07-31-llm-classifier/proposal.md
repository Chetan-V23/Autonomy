## Why

The launcher state machine (Change 4) currently transitions to `UNLOCKED` for any non-empty text submission. The core Autonomy product requires classifying the user's intention as `PRODUCTIVE`, `UNPRODUCTIVE`, or `INVALID`, with each result driving a different state transition. This change introduces the classifier abstraction and a keyword-based fake implementation, so the intent-to-state pipeline is fully functional and testable before the real Gemini Nano integration (Change 8).

## What Changes

- Define an `IntentClassifier` interface with a single `suspend fun classify(text: String): ClassificationResult`
- Define `ClassificationResult` enum: `PRODUCTIVE`, `UNPRODUCTIVE`, `INVALID`
- Implement `FakeClassifier` — keyword-based classification (e.g., "instagram" → UNPRODUCTIVE, "email" → PRODUCTIVE, gibberish → INVALID)
- Wire `IntentEntryFragment` to use the classifier: Submit → classify → transition to `UNLOCKED`, `TIMED_UNLOCK`, or stay `LOCKED` based on result
- Show classification feedback to the user (toast/text indicating what happened)

## Capabilities

### New Capabilities

- `intent-classifier`: The abstraction for classifying user intent text into PRODUCTIVE/UNPRODUCTIVE/INVALID, with a fake keyword-based implementation for development and testing

### Modified Capabilities

- `launcher-state`: The state machine transitions now depend on classification results rather than simply accepting any non-empty text

## Impact

- **New files**: `IntentClassifier.kt` (interface), `ClassificationResult.kt` (enum), `FakeClassifier.kt` (keyword-based implementation)
- **Modified files**: `IntentEntryFragment.kt` (replace direct `viewModel.unlock()` with classifier call + result-based transition), `LauncherViewModel.kt` (add `classifyAndTransition()` method or let fragment handle transitions)
- **No new dependencies** — pure Kotlin logic
