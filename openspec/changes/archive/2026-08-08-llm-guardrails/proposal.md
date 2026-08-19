## Why

The LLM classifier has two significant quality issues:

1. **Over-strict classification** — Legitimate daily tasks like "I want to order food" or "I want to check the weather" are classified as UNPRODUCTIVE because the model only has two intent categories (PRODUCTIVE vs. UNPRODUCTIVE). There's no middle tier for routine tasks that aren't "work" but aren't "mindless scrolling" either. This punishes normal phone use with a timer and degrades trust in the system.

2. **No query answering** — Users naturally type questions like "how many litres in 15 gallons" or "what time is it in Tokyo". The current classifier treats these as usage intents and tries to classify them, often returning INVALID or misclassifying. The on-device LLM is capable of answering simple factual questions — it should do so instead of forcing a classification.

## What Changes

- Add a **ROUTINE** classification tier for everyday tasks (ordering food, checking weather, shopping, setting alarms). ROUTINE gives a full unlock, same as PRODUCTIVE, with a distinct Toast: "✓ Routine — apps unlocked"
- Convert `ClassificationResult` from an **enum** to a **sealed class** with `Classification(type: ClassificationType)` and `QueryAnswer(answer: String)` subclasses
- Overhaul the LLM prompt to handle **three responsibilities**: classify intents (PRODUCTIVE/ROUTINE/UNPRODUCTIVE/INVALID), detect questions, and answer questions briefly
- Add **query answering mode**: when the LLM detects a question, it returns the answer directly. The answer is shown in an **AlertDialog** with a Dismiss button. No state change occurs — apps stay locked/unlocked as they were
- Update `FakeClassifier` with ROUTINE keywords and basic query detection (questions starting with how/what/why/when/where)
- Update `submitIntent()` flow to handle the new `QueryAnswer` path (no state change, return answer to UI)

## Capabilities

### Modified Capabilities

- `intent-classifier`: Classification expanded from 3 to 4 categories (PRODUCTIVE, ROUTINE, UNPRODUCTIVE, INVALID) plus a new QUERY response type. FakeClassifier updated with ROUTINE keywords and query detection.
- `gemini-nano`: LLM prompt overhauled for 4-way classification + query answering

## Impact

- **Modified files**: `ClassificationResult.kt` (enum → sealed class), `IntentClassifier.kt` (return type change), `FakeClassifier.kt` (add ROUTINE keywords, query detection), `GeminiNanoClassifier.kt` (new prompt, new response parser), `LauncherViewModel.kt` (handle ROUTINE and QueryAnswer in submitIntent), `IntentEntryFragment.kt` (AlertDialog for queries, new Toast for ROUTINE)
- **Modified tests**: `FakeClassifierTest.kt` (test ROUTINE classification and query detection)
- **No new files, no new dependencies**
