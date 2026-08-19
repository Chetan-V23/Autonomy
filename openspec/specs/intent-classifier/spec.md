# intent-classifier Specification

## Purpose
Define the intent classification interface, Gemini Nano / fake fallback implementations, and query answering driving the launcher state transitions.

## Requirements

### Requirement: Intent classification interface
The application SHALL define an `IntentClassifier` interface for classifying user intent text and answering questions.

#### Scenario: Classifier contract
- **WHEN** the classifier is invoked with a text string
- **THEN** it SHALL return a `ClassificationResult` which is either a `Classification(type: ClassificationType)` or a `QueryAnswer(answer: String)`
- **AND** `ClassificationType` SHALL be an enum with values: `PRODUCTIVE`, `ROUTINE`, `UNPRODUCTIVE`, `INVALID`

#### Scenario: Classifier is suspend-capable
- **WHEN** the classifier is called
- **THEN** the call SHALL be a Kotlin suspend function to support async implementations

### Requirement: Four-tier intent classification
The classifier SHALL categorize user intentions into four tiers instead of three.

#### Scenario: PRODUCTIVE classification
- **WHEN** the user states a work-related, educational, or professional intention
- **THEN** the classifier SHALL return `Classification(PRODUCTIVE)`
- **AND** the launcher SHALL fully unlock
- **AND** the Toast SHALL show "✓ Productive — apps unlocked"

#### Scenario: ROUTINE classification
- **WHEN** the user states an everyday task like ordering food, checking weather, shopping, setting alarms, or making payments
- **THEN** the classifier SHALL return `Classification(ROUTINE)`
- **AND** the launcher SHALL fully unlock (same as PRODUCTIVE)
- **AND** the Toast SHALL show "✓ Routine — apps unlocked"

#### Scenario: UNPRODUCTIVE classification
- **WHEN** the user states an intention involving social media scrolling, gaming, watching random videos, or browsing memes
- **THEN** the classifier SHALL return `Classification(UNPRODUCTIVE)`
- **AND** the launcher SHALL start a timed unlock session

#### Scenario: INVALID classification
- **WHEN** the input is gibberish, nonsensical, or too vague
- **THEN** the classifier SHALL return `Classification(INVALID)`
- **AND** the launcher SHALL stay locked

### Requirement: Query detection and answering
The classifier SHALL detect when the user asks a question and provide a brief answer.

#### Scenario: Question detected by LLM
- **WHEN** the user types a question
- **AND** Gemini Nano is available
- **THEN** the classifier SHALL return `QueryAnswer(answer)` with a brief, concise answer

#### Scenario: Question detected by fallback classifier
- **WHEN** the user types a question (starts with how/what/why/when/where/who/which, or ends with "?")
- **AND** Gemini Nano is NOT available
- **THEN** the classifier SHALL return `QueryAnswer("I can only answer questions when Gemini Nano is available.")`

#### Scenario: Query answer display
- **WHEN** a `QueryAnswer` result is returned
- **THEN** an AlertDialog SHALL be shown with the title "Answer", the answer text as message, and a "Dismiss" button

#### Scenario: No state change on query
- **WHEN** a `QueryAnswer` result is returned
- **THEN** the launcher state SHALL NOT change
- **AND** no usage event SHALL be recorded

### Requirement: Fake keyword-based classifier
The application SHALL include a `FakeClassifier` implementation that classifies intent text using keyword matching and query detection.

#### Scenario: Query word or question mark detected
- **WHEN** the input text starts with a question word or ends with "?"
- **THEN** the classifier SHALL return `QueryAnswer("I can only answer questions when Gemini Nano is available.")`

#### Scenario: Unproductive keyword detected
- **WHEN** the user submits text containing an unproductive keyword
- **THEN** the classifier SHALL return `Classification(UNPRODUCTIVE)`

#### Scenario: Routine keyword detected
- **WHEN** the user submits text containing a routine keyword (e.g., "food", "order", "weather", "alarm", "pay", "shop")
- **AND** no unproductive keyword is present
- **THEN** the classifier SHALL return `Classification(ROUTINE)`

#### Scenario: Productive keyword detected
- **WHEN** the user submits text containing a productive keyword
- **AND** no unproductive or routine keyword is present
- **THEN** the classifier SHALL return `Classification(PRODUCTIVE)`

#### Scenario: Gibberish or too-short input
- **WHEN** the user submits text that is fewer than 12 characters (and is not a query)
- **THEN** the classifier SHALL return `Classification(INVALID)`

#### Scenario: Ambiguous input defaults to productive
- **WHEN** the user submits text that contains no recognized keywords
- **AND** the text is 12 or more characters
- **THEN** the classifier SHALL return `Classification(PRODUCTIVE)`
