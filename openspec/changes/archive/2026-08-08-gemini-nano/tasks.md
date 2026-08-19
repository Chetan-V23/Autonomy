## 1. Dependencies

- [x] 1.1 Add `com.google.mlkit:genai-prompt:1.0.0-beta2` to version catalog and `app/build.gradle.kts`

## 2. GeminiNanoClassifier

- [x] 2.1 Create `GeminiNanoClassifier.kt` in `com.autonomy.launcher.llm` — implements `IntentClassifier`, takes `FakeClassifier` as fallback parameter
- [x] 2.2 Implement model availability check via `Generation.getClient().checkStatus()` — AVAILABLE → infer, DOWNLOADABLE → trigger download + fallback, UNAVAILABLE → fallback
- [x] 2.3 Implement classification prompt with few-shot examples (productive/unproductive/invalid) and single-word response instruction
- [x] 2.4 Implement response parsing — exact match → contains keyword → default to PRODUCTIVE
- [x] 2.5 Implement 5-second timeout via `withTimeoutOrNull` — on timeout, fall back to `FakeClassifier`
- [x] 2.6 Handle exceptions (model error, AICore crash) — catch, log, fall back to `FakeClassifier`

## 3. ViewModel Integration

- [x] 3.1 Update `LauncherViewModel.kt` — replace `FakeClassifier()` with `GeminiNanoClassifier(FakeClassifier())` as the classifier instance

## 4. Verification

- [x] 4.1 Build with `./gradlew assembleDebug` — no errors
- [x] 4.2 Test on Pixel device with AICore — verify Gemini Nano classifies intents correctly
- [x] 4.3 Test fallback — verify FakeClassifier is used when Gemini Nano is unavailable (e.g., on emulator)
- [x] 4.4 Verify timeout handling — if model is slow, fallback kicks in within 5 seconds
