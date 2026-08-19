## Context

`ClassificationResult` is currently an enum with `PRODUCTIVE`, `UNPRODUCTIVE`, `INVALID`. The `IntentClassifier` interface returns this enum. `LauncherViewModel.submitIntent()` maps each result to a state transition. The `GeminiNanoClassifier` uses a few-shot prompt that classifies into these three categories. The `FakeClassifier` uses keyword lists with a 12-char minimum.

The prompt currently asks for "ONLY one word" — this needs to change to support both single-word classifications and multi-word query answers.

## Goals / Non-Goals

**Goals:**
- ROUTINE classification tier: ordering food, checking weather, shopping, quick errands → full unlock
- Query detection and answering: "how many litres in 15 gallons" → AlertDialog with answer, no state change
- ClassificationResult → sealed class for type-safe handling of classification vs. query answer
- Updated LLM prompt with 4 intent categories + query answering instruction
- Updated FakeClassifier with ROUTINE keywords and basic question-word detection
- Updated tests

**Non-Goals:**
- Multi-turn conversation — one question, one answer, done
- Streaming query answers — single response, shown in dialog
- Query history / answer persistence — ephemeral, dismiss and gone
- Prompt injection protection — separate future work
- Input length validation (min words) — deferring; the LLM handles short input via INVALID

## Decisions

### D1: ClassificationResult as sealed class

**Decision**: Replace the enum with:

```kotlin
sealed class ClassificationResult {
    data class Classification(val type: ClassificationType) : ClassificationResult()
    data class QueryAnswer(val answer: String) : ClassificationResult()
}

enum class ClassificationType {
    PRODUCTIVE, ROUTINE, UNPRODUCTIVE, INVALID
}
```

**Rationale**: A sealed class cleanly separates the two result kinds. `Classification` carries a type enum for the 4 categories. `QueryAnswer` carries the answer string. The `when` blocks in ViewModel and Fragment can exhaustively handle both branches.

### D2: ROUTINE classification — same unlock behavior as PRODUCTIVE

**Decision**: ROUTINE maps to `viewModel.unlock()` (full unlock), same as PRODUCTIVE. The only difference is the Toast message: "✓ Routine — apps unlocked" vs. "✓ Productive — apps unlocked". Stats recording: ROUTINE also records a `SUBMISSION` and `UNLOCK` event.

**Rationale**: From the system's perspective, ROUTINE and PRODUCTIVE are equivalent — the user stated a legitimate intention and gets full access. The distinction is purely for user feedback — "Routine" tells the user "I understood this isn't work, but it's a valid daily task."

### D3: Query answering via AlertDialog

**Decision**: When `submitIntent()` returns `QueryAnswer(answer)`, the `IntentEntryFragment` shows an `AlertDialog` with:
- Title: "Answer"
- Message: the LLM's answer text
- Single button: "Dismiss"
No state change occurs. The apps remain in their current state (locked or unlocked). No usage event is recorded for queries.

**Rationale**: An AlertDialog persists until the user actively dismisses it, unlike a Toast which vanishes. The user can read the answer at their pace. The lack of state change means queries are "free" — the user isn't penalized or rewarded for asking questions.

### D4: Revised LLM prompt

**Decision**: The new prompt structure:

```
You are a smart assistant for a mindful phone usage app.
The user will type either a USAGE INTENTION or a QUESTION.

If it is a USAGE INTENTION, classify it into one category.
Respond with ONLY the category word:
  PRODUCTIVE: work, studying, banking, navigation, communication, health, learning, coding
  ROUTINE: ordering food, checking weather, shopping, setting alarm, making payment, quick errands
  UNPRODUCTIVE: social media scrolling, gaming, watching random videos, browsing memes, doomscrolling
  INVALID: gibberish, nonsensical text, too vague, single app name without context

If it is a QUESTION, answer it briefly and concisely.
Respond with: ANSWER: <your brief answer>

Examples:
"I want to check my work email" → PRODUCTIVE
"I want to order food" → ROUTINE
"I want to scroll through Instagram" → UNPRODUCTIVE
"I need to pay the electricity bill" → ROUTINE
"asdfghjkl" → INVALID
"How many litres are in 15 gallons" → ANSWER: 56.78 litres
"What is the capital of France" → ANSWER: Paris
"I want to study for my exam" → PRODUCTIVE
"I want to check the weather" → ROUTINE
"I want to play mobile games" → UNPRODUCTIVE

Now process: "{user_text}"
```

**Rationale**: The prompt clearly separates the two modes (intent vs. question). The "ANSWER:" prefix makes parsing unambiguous — if the response starts with "ANSWER:", it's a query answer; otherwise, it's a classification word. Few-shot examples cover both modes.

### D5: Response parsing update

**Decision**: In `GeminiNanoClassifier.parseResponse()`:
1. If response starts with "ANSWER:" → return `QueryAnswer(answer)` with the text after the prefix
2. Otherwise, try exact match against `ClassificationType` values
3. If no exact match, search for keywords (UNPRODUCTIVE, ROUTINE, INVALID, PRODUCTIVE — in that order)
4. If still no match, default to `Classification(PRODUCTIVE)`

Order matters: check UNPRODUCTIVE before PRODUCTIVE (since "UNPRODUCTIVE" contains "PRODUCTIVE").

**Rationale**: The "ANSWER:" prefix is a reliable signal. For classification words, the cascading parse from the existing code works well with the addition of ROUTINE.

### D6: FakeClassifier updates

**Decision**: Add ROUTINE keywords: `"food"`, `"order"`, `"weather"`, `"alarm"`, `"pay"`, `"shop"`, `"buy"`, `"delivery"`, `"uber"`, `"grocery"`. Add query detection: if the trimmed text starts with a question word (`how`, `what`, `why`, `when`, `where`, `who`, `which`) or ends with `?`, return `QueryAnswer("I can only answer questions when Gemini Nano is available.")`.

**Rationale**: The FakeClassifier is the fallback. ROUTINE keywords prevent false UNPRODUCTIVE judgments. For queries, the fake classifier can't actually answer, so it returns a helpful message explaining the limitation.

## Risks / Trade-offs

- **Risk**: Gemini Nano may struggle to consistently produce the "ANSWER:" prefix → **Mitigation**: The few-shot examples strongly prime this format. If the response doesn't match any classification word AND doesn't start with "ANSWER:", we can check if it looks like an answer (contains spaces, is longer than one word) and treat it as a QueryAnswer.
- **Risk**: ROUTINE category may be too broad — "I want to watch a cooking tutorial" could be ROUTINE or PRODUCTIVE → **Mitigation**: Acceptable ambiguity. Both result in full unlock, so the practical impact is zero.
- **Trade-off**: FakeClassifier can't answer queries — it returns a "not available" message → acceptable, the fallback is for when Gemini Nano is unavailable, which is already a degraded experience.
