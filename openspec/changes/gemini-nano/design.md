## Context

The `IntentClassifier` interface already exists with a `FakeClassifier` implementation. The `LauncherViewModel` calls `classifier.classify(text)` and maps the `ClassificationResult` to state transitions. The swap point is clean — only the classifier instance needs to change. Gemini Nano runs on-device via the AICore system service, accessed through the ML Kit GenAI Prompt API.

The project targets Pixel devices (Decision #3) and uses Gemini Nano via ML Kit (Decision #2). The LLM capability level is Level 1 — Chatbot (Decision #4): pure text classification with no device access or tools.

## Goals / Non-Goals

**Goals:**
- Implement `GeminiNanoClassifier` using ML Kit GenAI Prompt API (`com.google.mlkit:genai-prompt`)
- Engineer a classification prompt with few-shot examples covering productive, unproductive, and invalid cases
- Parse the LLM's free-text response into `ClassificationResult` enum
- Handle model unavailability gracefully — fall back to `FakeClassifier`
- Handle inference timeout — fall back to `FakeClassifier` result
- Keep `FakeClassifier` as the fallback and for unit testing

**Non-Goals:**
- Structured output / JSON mode — Gemini Nano Prompt API returns free text; we parse it
- Model fine-tuning or custom training
- Guardrails against prompt injection — Change 9
- Streaming responses — classification is short, single-shot is sufficient
- Cloud fallback — on-device only per project constraints

## Decisions

### D1: ML Kit GenAI Prompt API

**Decision**: Use `com.google.mlkit:genai-prompt` with `Generation.getClient()` to send classification prompts to Gemini Nano.

**Rationale**: This is the official Google API for custom on-device Gemini Nano inference on Android. It handles model lifecycle, AICore communication, and device compatibility. The Prompt API gives full control over the prompt text, which is what we need for intent classification.

**Alternatives considered**: Direct AICore binding — too low-level and undocumented. Firebase AI Logic — requires cloud, we want on-device only.

### D2: Few-shot classification prompt

**Decision**: Use a system prompt like:
```
You are an intent classifier for a mindful phone usage app.
Classify the user's stated intention into exactly one category.
Respond with ONLY one word: PRODUCTIVE, UNPRODUCTIVE, or INVALID.

PRODUCTIVE: work, studying, banking, navigation, communication, health, learning
UNPRODUCTIVE: social media scrolling, gaming, watching random videos, browsing memes
INVALID: gibberish, nonsensical text, too vague to determine intent

Examples:
"I want to check my work email" → PRODUCTIVE
"I want to scroll through Instagram" → UNPRODUCTIVE
"I want to watch TikTok reels" → UNPRODUCTIVE
"I need to navigate to the office" → PRODUCTIVE
"asdfghjkl" → INVALID
"I want to study for my exam" → PRODUCTIVE
"I want to play mobile games" → UNPRODUCTIVE
"I want to do something" → PRODUCTIVE

Now classify: "{user_text}"
```

**Rationale**: Few-shot examples anchor the model's behavior. Requesting a single-word response makes parsing simple and reliable. The "benefit of the doubt" for ambiguous intents is shown via the "I want to do something" → PRODUCTIVE example.

### D3: Response parsing with fallback

**Decision**: Parse the LLM response by trimming whitespace, converting to uppercase, and matching against "PRODUCTIVE", "UNPRODUCTIVE", "INVALID". If the response doesn't match any of these (e.g., the model returns a sentence), search for the keywords in the response text. If still no match, default to `PRODUCTIVE` (benefit of the doubt).

**Rationale**: LLMs don't always follow instructions perfectly. The cascading parse (exact match → contains keyword → default) maximizes robustness. Defaulting to PRODUCTIVE matches the established behavior of the FakeClassifier.

### D4: Model availability check and fallback chain

**Decision**: In `GeminiNanoClassifier.classify()`:
1. Check `Generation.getClient().checkStatus()`
2. If `AVAILABLE` → send prompt and parse response
3. If `DOWNLOADABLE` → trigger download, fall back to `FakeClassifier` for this call
4. If `UNAVAILABLE` → fall back to `FakeClassifier`
5. On any exception/timeout → fall back to `FakeClassifier`

**Rationale**: The model may not be downloaded yet (first use) or may be unavailable on non-Pixel devices. Graceful fallback ensures the app is always functional. The fallback is invisible to the user — they get a classification either way.

### D5: Timeout handling

**Decision**: Wrap the inference call in `withTimeoutOrNull(5000)`. If it times out, fall back to `FakeClassifier`.

**Rationale**: On-device inference is typically fast (<2 seconds), but model loading on first call can be slow. A 5-second timeout prevents the UI from hanging. The user sees a brief delay, then gets a result.

## Risks / Trade-offs

- **Risk**: Gemini Nano may not be available on the test device if AICore is not updated → **Mitigation**: Fallback to FakeClassifier. Log the unavailability for debugging.
- **Risk**: The model may return unexpected response formats → **Mitigation**: Cascading parse logic with generous keyword matching. Default to PRODUCTIVE.
- **Risk**: First inference after install may be slow (model loading) → **Mitigation**: 5-second timeout with fallback. Future: pre-load model on app start.
- **Trade-off**: No structured output / JSON mode available in Gemini Nano Prompt API → we rely on prompt engineering for single-word responses, which works well in practice for simple classification tasks.
