# gemini-nano Specification

## Purpose
Define the integration of Gemini Nano via ML Kit GenAI Prompt API for on-device intent classification with automatic fallback to FakeClassifier when model is unavailable or slow.

## Requirements

### Requirement: Gemini Nano on-device inference
The application SHALL use Gemini Nano via the ML Kit GenAI Prompt API for on-device intent classification.

#### Scenario: Model available and classifies intent
- **WHEN** the user submits an intention
- **AND** Gemini Nano is available on-device
- **THEN** the classifier SHALL send the intention text to Gemini Nano with a classification prompt
- **AND** the classifier SHALL parse the response into `PRODUCTIVE`, `UNPRODUCTIVE`, or `INVALID`

#### Scenario: Model not available — fallback
- **WHEN** the user submits an intention
- **AND** Gemini Nano is not available on-device (not downloaded or device unsupported)
- **THEN** the classifier SHALL fall back to the `FakeClassifier` keyword-based implementation
- **AND** the classification SHALL still return a valid `ClassificationResult`

#### Scenario: Inference timeout — fallback
- **WHEN** the Gemini Nano inference takes longer than 5 seconds
- **THEN** the classifier SHALL cancel the inference
- **AND** the classifier SHALL fall back to the `FakeClassifier`

#### Scenario: Unexpected response format — fallback parsing
- **WHEN** Gemini Nano returns a response that is not exactly "PRODUCTIVE", "UNPRODUCTIVE", or "INVALID"
- **THEN** the classifier SHALL search the response text for these keywords (case-insensitive)
- **AND** if no keyword is found, SHALL default to `PRODUCTIVE`

### Requirement: Classification prompt with few-shot examples
The classifier SHALL use a prompt that includes few-shot examples to guide Gemini Nano's classification.

#### Scenario: Prompt structure
- **WHEN** a classification prompt is sent to Gemini Nano
- **THEN** the prompt SHALL include category definitions for PRODUCTIVE, UNPRODUCTIVE, and INVALID
- **AND** the prompt SHALL include at least 6 few-shot examples covering all three categories
- **AND** the prompt SHALL instruct the model to respond with only one word

### Requirement: Model availability check
The application SHALL check Gemini Nano availability before attempting inference.

#### Scenario: Model downloadable
- **WHEN** the model status is DOWNLOADABLE
- **THEN** the classifier SHALL trigger a download for future use
- **AND** the classifier SHALL fall back to `FakeClassifier` for the current classification
