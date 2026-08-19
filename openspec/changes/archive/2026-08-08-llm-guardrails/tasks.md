## 1. Type System Overhaul

- [x] 1.1 Create `ClassificationType.kt` — enum with `PRODUCTIVE`, `ROUTINE`, `UNPRODUCTIVE`, `INVALID`
- [x] 1.2 Rewrite `ClassificationResult.kt` — sealed class with `Classification(type: ClassificationType)` and `QueryAnswer(answer: String)` subclasses
- [x] 1.3 Update `IntentClassifier.kt` — return type is already `ClassificationResult`, no interface change needed (verify)

## 2. FakeClassifier Update

- [x] 2.1 Update `FakeClassifier.kt` — add `routineKeywords` list: "food", "order", "weather", "alarm", "pay", "shop", "buy", "delivery", "uber", "grocery"
- [x] 2.2 Add query detection — if text starts with question words (how/what/why/when/where/who/which) or ends with "?", return `QueryAnswer("I can only answer questions when Gemini Nano is available.")`
- [x] 2.3 Update classification return values — wrap existing returns in `Classification(ClassificationType.XXX)`, add ROUTINE check between UNPRODUCTIVE and PRODUCTIVE checks

## 3. GeminiNanoClassifier Update

- [x] 3.1 Update prompt in `GeminiNanoClassifier.kt` — 4 categories (PRODUCTIVE, ROUTINE, UNPRODUCTIVE, INVALID) + query answering with "ANSWER:" prefix + few-shot examples for all 5 paths
- [x] 3.2 Update `parseResponse()` — check for "ANSWER:" prefix first → return `QueryAnswer`. Then try `ClassificationType.valueOf()` for exact match. Then keyword search (UNPRODUCTIVE before PRODUCTIVE). Default to `Classification(PRODUCTIVE)`
- [x] 3.3 Update fallback returns — wrap `fallback.classify()` calls (already returns new sealed type, no change needed)

## 4. ViewModel Update

- [x] 4.1 Update `LauncherViewModel.submitIntent()` — handle `Classification(ROUTINE)` same as PRODUCTIVE (unlock, record events). Handle `QueryAnswer` → no state change, no events, just return the result

## 5. UI Update

- [x] 5.1 Update `IntentEntryFragment.kt` — handle `Classification` with a `when` on `.type`: PRODUCTIVE Toast, ROUTINE Toast ("✓ Routine — apps unlocked"), UNPRODUCTIVE Toast (unchanged), INVALID Toast (unchanged)
- [x] 5.2 Handle `QueryAnswer` — show `AlertDialog` with title "Answer", message = `answer`, positive button "Dismiss"

## 6. Test Updates

- [x] 6.1 Update `FakeClassifierTest.kt` — add tests for ROUTINE classification (food, weather, etc.), query detection (question words, "?" suffix), and update existing tests for new sealed class structure

## 7. Verification

- [x] 7.1 Build with `./gradlew assembleDebug` — no errors
- [x] 7.2 Run unit tests — all pass
- [x] 7.3 Test "I want to order food" → classified as ROUTINE, full unlock
- [x] 7.4 Test "How many litres in 15 gallons" → AlertDialog with answer, no state change
- [x] 7.5 Test "I want to scroll Instagram" → UNPRODUCTIVE, timer starts (unchanged)
- [x] 7.6 Test "I want to check work email" → PRODUCTIVE, full unlock (unchanged)
- [x] 7.7 Test fallback: query on emulator → "I can only answer questions when Gemini Nano is available."
