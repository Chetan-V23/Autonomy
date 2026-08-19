## MODIFIED Requirements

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

#### Scenario: UNPRODUCTIVE classification (unchanged behavior)
- **WHEN** the user states an intention involving social media scrolling, gaming, watching random videos, or browsing memes
- **THEN** the classifier SHALL return `Classification(UNPRODUCTIVE)`
- **AND** the launcher SHALL start a timed unlock session

#### Scenario: INVALID classification (unchanged behavior)
- **WHEN** the input is gibberish, nonsensical, or too vague
- **THEN** the classifier SHALL return `Classification(INVALID)`
- **AND** the launcher SHALL stay locked

### Requirement: Query detection and answering
The classifier SHALL detect when the user asks a question and provide a brief answer.

#### Scenario: Question detected by LLM
- **WHEN** the user types a question (e.g., "how many litres in 15 gallons")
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

### Requirement: ClassificationResult sealed class
The `ClassificationResult` type SHALL be a sealed class supporting both classification and query answer results.

#### Scenario: Type structure
- **WHEN** the classifier returns a result
- **THEN** the result SHALL be either a `Classification(type: ClassificationType)` or a `QueryAnswer(answer: String)`
- **AND** `ClassificationType` SHALL be an enum with values: `PRODUCTIVE`, `ROUTINE`, `UNPRODUCTIVE`, `INVALID`
