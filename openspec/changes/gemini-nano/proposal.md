## Why

The launcher currently uses a `FakeClassifier` with hardcoded keyword lists to classify user intent. While this demonstrates the full flow, it's brittle — any intent without a matching keyword defaults to "productive" regardless of actual intent. Replacing it with Gemini Nano (on-device, via ML Kit GenAI Prompt API) enables natural language understanding that can handle nuanced, novel, and creative phrasing of intentions without requiring keyword maintenance.

## What Changes

- Add `com.google.mlkit:genai-prompt` dependency for the ML Kit GenAI Prompt API
- Create `GeminiNanoClassifier` implementing `IntentClassifier` — uses Gemini Nano to classify intent text
- Include a classification prompt with few-shot examples for productive/unproductive/invalid outcomes
- Parse the LLM's text response into `ClassificationResult`
- Handle model availability: check if Gemini Nano is available on-device, fall back to `FakeClassifier` if not
- Switch `LauncherViewModel` from `FakeClassifier` to `GeminiNanoClassifier` (with automatic fallback)

## Capabilities

### New Capabilities

- `gemini-nano`: On-device Gemini Nano integration via ML Kit GenAI Prompt API, replacing the fake keyword classifier with natural language understanding

### Modified Capabilities

- `intent-classifier`: The classifier implementation changes from keyword-based to LLM-based, with the fake classifier retained as a fallback

## Impact

- **New files**: `GeminiNanoClassifier.kt` (ML Kit GenAI integration with prompt, parsing, and fallback)
- **Modified files**: `LauncherViewModel.kt` (switch classifier from `FakeClassifier` to `GeminiNanoClassifier`), `app/build.gradle.kts` (add ML Kit GenAI dependency)
- **Dependencies**: `com.google.mlkit:genai-prompt:1.0.0-beta2`
- **Runtime requirement**: AICore system app must be present and up-to-date on the device (standard on Pixel)
