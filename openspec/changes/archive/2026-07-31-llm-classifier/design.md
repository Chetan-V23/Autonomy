## Context

The launcher has a state machine (`LOCKED` → `UNLOCKED` / `TIMED_UNLOCK`) and an intent entry screen where users type their intention. Currently, `IntentEntryFragment` calls `viewModel.unlock()` directly for any non-empty text. The architecture sketch calls for an `IntentClassifier` interface with swappable implementations — a `FakeClassifier` for development and a `GeminiNanoClassifier` later (Change 8).

The fake classifier needs to be convincing enough to demonstrate the full flow: productive intents unlock freely, unproductive intents unlock with a timer flag, and invalid/gibberish text rejects the unlock.

## Goals / Non-Goals

**Goals:**
- Define `IntentClassifier` interface and `ClassificationResult` enum
- Implement `FakeClassifier` with keyword matching for productive/unproductive/invalid classification
- Wire the classifier into `IntentEntryFragment` → classify → state transition
- Show the user what happened ("Productive — apps unlocked", "Unproductive — 10 min timer", "Invalid — try again")
- Make the classifier easily swappable (constructor injection into ViewModel or fragment)

**Non-Goals:**
- Real Gemini Nano / ML Kit integration — Change 8
- Timer countdown or floating overlay — Change 6
- Prompt engineering or guardrails — Changes 8 & 9
- Persisting classification results — Change 7

## Decisions

### D1: IntentClassifier as a suspend interface

**Decision**: Define `IntentClassifier` as an interface with `suspend fun classify(text: String): ClassificationResult`. The return type is a simple enum.

**Rationale**: The real Gemini Nano classifier will be async (model loading, inference). Making the interface `suspend` from the start means consumers already handle it correctly with coroutines. The `FakeClassifier` implementation can just return immediately (suspend is a no-op for synchronous code).

### D2: ClassificationResult as enum

**Decision**: `enum class ClassificationResult { PRODUCTIVE, UNPRODUCTIVE, INVALID }`.

**Rationale**: Matches the three outcomes in the core flow diagram. Simple and sufficient. If we later need metadata (confidence score, explanation text), we can wrap it in a data class, but the enum is clean for now.

### D3: FakeClassifier with keyword lists

**Decision**: `FakeClassifier` uses two hardcoded keyword lists:
- **Unproductive keywords**: "instagram", "tiktok", "reddit", "youtube", "twitter", "snapchat", "game", "scroll", "reels", "memes"
- **Productive keywords**: "email", "work", "bank", "calendar", "call", "maps", "navigate", "study", "exercise", "read", "code", "meeting"
- **Logic**: If any unproductive keyword is found → `UNPRODUCTIVE`. Else if any productive keyword is found → `PRODUCTIVE`. Else if text is too short (<3 chars) or obvious gibberish → `INVALID`. Else → `PRODUCTIVE` (benefit of the doubt, matching real-world default).

**Rationale**: Simple enough to test the full flow, complex enough to demonstrate all three outcomes. The "benefit of the doubt" default matches the expected user experience — the LLM should only reject truly gibberish input.

### D4: Classifier lives in the ViewModel

**Decision**: `LauncherViewModel` receives an `IntentClassifier` instance (defaulting to `FakeClassifier`) and exposes a `suspend fun submitIntent(text: String)` that calls the classifier and updates `_state` based on the result.

**Rationale**: Centralizes the classify-then-transition logic in the ViewModel rather than the fragment. The fragment just calls `viewModel.submitIntent(text)` and observes the result. This keeps the fragment thin and makes testing easier. When the real classifier arrives (Change 8), only the ViewModel's classifier instance changes.

**Alternatives considered**: Classifier in the fragment — puts business logic in the UI layer, harder to test.

### D5: Package structure

**Decision**: Place classifier files in `com.autonomy.launcher.llm/` package: `IntentClassifier.kt`, `ClassificationResult.kt`, `FakeClassifier.kt`.

**Rationale**: Separates the LLM/classification concern from UI (`ui/`) and data (`data/`). The `llm` package will later also contain `GeminiNanoClassifier`.

## Risks / Trade-offs

- **Risk**: FakeClassifier keyword lists are incomplete — some obvious intents may classify incorrectly → **Mitigation**: Acceptable for dev/testing. The "benefit of the doubt" default (→ PRODUCTIVE) prevents false rejections. Lists can be expanded.
- **Risk**: ViewModel constructor injection requires a `ViewModelProvider.Factory` to pass the classifier → **Mitigation**: For now, instantiate `FakeClassifier` directly in the ViewModel. When the real classifier arrives (Change 8), introduce a factory or dependency injection.
- **Trade-off**: No loading/spinner during classification — FakeClassifier is instant → acceptable since the real classifier (Change 8) will add loading state if needed.
