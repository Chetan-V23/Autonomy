# intent-classifier Specification

## Purpose
Define the intent classification interface and its fake keyword-based implementation, driving the transition of launcher states based on the classified productivity of user intent.

## Requirements

### Requirement: Intent classification interface
The application SHALL define an `IntentClassifier` interface for classifying user intent text.

#### Scenario: Classifier contract
- **WHEN** the classifier is invoked with a text string
- **THEN** it SHALL return a `ClassificationResult` of `PRODUCTIVE`, `UNPRODUCTIVE`, or `INVALID`

#### Scenario: Classifier is suspend-capable
- **WHEN** the classifier is called
- **THEN** the call SHALL be a Kotlin suspend function to support async implementations

### Requirement: Fake keyword-based classifier
The application SHALL include a `FakeClassifier` implementation that classifies intent text using keyword matching.

#### Scenario: Unproductive keyword detected
- **WHEN** the user submits text containing an unproductive keyword (e.g., "instagram", "tiktok", "reddit", "youtube", "scroll")
- **THEN** the classifier SHALL return `UNPRODUCTIVE`

#### Scenario: Productive keyword detected
- **WHEN** the user submits text containing a productive keyword (e.g., "email", "work", "bank", "calendar", "study")
- **AND** no unproductive keyword is present
- **THEN** the classifier SHALL return `PRODUCTIVE`

#### Scenario: Gibberish or too-short input
- **WHEN** the user submits text that is fewer than 12 characters
- **OR** the text contains no recognizable words
- **THEN** the classifier SHALL return `INVALID`

#### Scenario: Ambiguous input defaults to productive
- **WHEN** the user submits text that contains no recognized productive or unproductive keywords
- **AND** the text is 3 or more characters
- **THEN** the classifier SHALL return `PRODUCTIVE` (benefit of the doubt)

### Requirement: Classification drives state transition
The intent entry submission SHALL use the classifier result to determine the launcher state transition.

#### Scenario: Productive classification unlocks
- **WHEN** the classifier returns `PRODUCTIVE`
- **THEN** the launcher state SHALL transition to `UNLOCKED`
- **AND** the user SHALL see feedback indicating productive intent recognized

#### Scenario: Unproductive classification triggers timed unlock
- **WHEN** the classifier returns `UNPRODUCTIVE`
- **THEN** the launcher state SHALL transition to `TIMED_UNLOCK`
- **AND** the user SHALL see feedback indicating unproductive intent with timer

#### Scenario: Invalid classification stays locked
- **WHEN** the classifier returns `INVALID`
- **THEN** the launcher state SHALL remain `LOCKED`
- **AND** the user SHALL see feedback asking them to try again with a clearer intention

### Requirement: Classification result feedback
The user SHALL receive visual feedback after submitting their intention.

#### Scenario: Feedback is shown after classification
- **WHEN** the user submits an intention
- **THEN** a brief message SHALL be displayed indicating the classification result
- **AND** the intention text field SHALL be cleared
