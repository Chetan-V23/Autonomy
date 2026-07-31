## MODIFIED Requirements

### Requirement: Fake keyword-based classifier
The `FakeClassifier` SHALL be retained as a fallback implementation when Gemini Nano is unavailable.

#### Scenario: Fallback usage
- **WHEN** Gemini Nano is not available, times out, or returns an error
- **THEN** the `FakeClassifier` SHALL be used to classify the intent text
- **AND** the classification result SHALL be identical to the existing keyword-based behavior
