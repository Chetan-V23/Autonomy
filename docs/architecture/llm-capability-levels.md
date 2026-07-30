# LLM Capability Levels

## Purpose

This document defines the capability levels used when designing and exploring LLM-powered features in the application.

The purpose is to prevent unnecessary escalation of LLM capabilities.

Always prefer the **lowest capability level that fully satisfies the requirement**.

The LLM should receive the minimum context, permissions, and capabilities necessary to accomplish the requested task.

---

# Capability Model

The application distinguishes four levels of LLM capability:

```text
Level 1
LLM as a Chatbot
        ↓
Level 2
LLM with Launcher Context
        ↓
Level 3
LLM with Explicit Tool Calling
        ↓
Level 4
LLM as an Autonomous Device Agent
```

Moving from one level to the next increases architectural complexity, security risk, privacy implications, and testing requirements.

Do not move to a higher level merely because the LLM technically supports it.

---

# Level 1 — LLM as a Chatbot

The LLM generates or analyzes text without direct awareness of the Android device or launcher state.

Examples:

* General conversation
* Answering questions
* Summarizing text
* Rewriting text
* Explaining concepts
* Generating code
* Analyzing user-provided content
* Creative writing

At this level:

* The LLM cannot access Android system state.
* The LLM cannot access launcher state.
* The LLM cannot execute device actions.
* The LLM cannot invoke Android APIs directly.

## Explore Considerations

When implementing Level 1 features, determine:

* Where inference occurs.
* Which model is used.
* Whether inference is local or remote.
* Whether conversations persist.
* Whether responses stream.
* Whether generation can be cancelled.
* How model loading is handled.
* What happens when the model is unavailable.
* How timeouts are handled.
* How errors are surfaced.
* What context window is required.
* Whether conversation history is persisted.

---

# Level 2 — LLM with Launcher Context

The LLM can access relevant, preferably read-only information about the launcher or device environment.

The LLM can reason about the provided context but cannot directly modify device state.

Examples:

* "What apps do I have installed?"
* "Which apps did I use recently?"
* "What apps are on my home screen?"
* "Which apps are in my favorites?"
* "What is the current time?"
* "What notifications are available?"

The application should provide context through controlled interfaces rather than unrestricted access to application or device data.

## Context Principles

Context should be:

* Minimal
* Relevant
* Explicitly defined
* Structured where practical
* Scoped to the current task
* Read-only unless a higher capability level is required

Avoid providing the entire device state to the LLM when a smaller subset is sufficient.

## Explore Considerations

Determine:

* Exactly what information is exposed.
* Why the LLM needs that information.
* Whether context is always included or retrieved on demand.
* Which Android APIs provide the information.
* Whether the information is cached.
* Whether the information is persisted.
* Whether the information contains sensitive data.
* Whether the information should be redacted.
* Whether the context is represented as raw text or structured data.

## Preferred Pattern

Prefer:

```text
Android System
      ↓
Narrow Context Provider
      ↓
Structured Context
      ↓
LLM
```

Avoid:

```text
Android System
      ↓
Unrestricted Device Access
      ↓
LLM
```

---

# Level 3 — LLM with Explicit Tool Calling

The LLM can request actions through explicitly defined application tools.

Examples:

```text
search_apps(query)
open_app(packageName)
add_to_favorites(packageName)
remove_from_favorites(packageName)
create_launcher_shortcut(...)
```

The LLM must never directly manipulate Android state.

All actions must pass through a controlled tool boundary.

## Tool Architecture

Prefer:

```text
User
  ↓
LLM
  ↓
Tool Request
  ↓
Tool Validation
  ↓
Authorization / Confirmation
  ↓
Tool Execution
  ↓
Tool Result
  ↓
LLM
  ↓
User
```

The LLM should not have direct access to:

* Android APIs
* Database connections
* File systems
* Network clients
* System services

Instead, expose narrowly scoped capabilities through tools.

---

# Tool Definition Requirements

Every LLM tool should have:

* A unique name.
* A clear purpose.
* A defined input schema.
* A defined output schema.
* Input validation.
* Error handling.
* Authorization rules.
* Permission requirements.
* Clearly defined side effects.

Each tool should be classified as either:

### Read-only

Does not change state.

Examples:

```text
search_apps()
get_favorite_apps()
get_recent_apps()
get_launcher_state()
```

### Mutating

Changes application or device state.

Examples:

```text
open_app()
add_to_favorites()
remove_from_favorites()
create_shortcut()
```

Mutating tools require additional consideration for confirmation, authorization, and reversibility.

---

# Tool Design Principles

## Narrow Capabilities

Prefer:

```text
open_app(packageName)
```

over:

```text
execute_android_command(command)
```

Prefer:

```text
search_apps(query)
```

over:

```text
query_application_database(sql)
```

Tools should represent meaningful application capabilities rather than exposing low-level implementation details.

## Deterministic Logic

Ask:

> Does this task actually require the LLM?

If the application can determine the result deterministically, prefer normal application logic.

For example, if the user selects an app from a search result, the application should open the app directly.

The LLM should be involved when natural-language understanding, reasoning, or intent interpretation is required.

---

# Confirmation Requirements

Before implementing a mutating tool, determine:

* Is the action reversible?
* Is the action destructive?
* Does it affect private information?
* Does it affect external systems?
* Does it have financial consequences?
* Is it visible to other people?
* Can it cause meaningful device changes?

Potentially destructive, irreversible, privacy-sensitive, financial, or externally visible actions should require explicit user confirmation unless the user has intentionally configured a trusted automation policy.

Examples that generally require confirmation:

* Sending messages
* Deleting data
* Making purchases
* Changing security settings
* Sharing private information
* Performing irreversible operations

Examples that may not require confirmation:

* Searching installed apps
* Reading launcher state
* Opening an application
* Filtering search results

The confirmation policy should be explicit rather than decided implicitly by the LLM.

---

# Level 4 — LLM as an Autonomous Device Agent

The LLM can plan and execute multiple actions to accomplish a user goal.

Examples:

> "Clean up my home screen."

> "Find the restaurant reservation in my email and add it to my calendar."

> "Set up my phone for my trip tomorrow."

> "Find my photos from the trip and organize them."

This level introduces autonomous planning and multi-step execution.

It should only be introduced after the underlying tool architecture is stable.

---

# Agent Architecture

Prefer:

```text
User Goal
    ↓
LLM Planner
    ↓
Proposed Plan
    ↓
Policy / Authorization Layer
    ↓
Tool Executor
    ↓
Tool Result
    ↓
LLM Replanning
    ↓
Next Action
```

Do not allow the LLM to directly execute arbitrary operations.

---

# Agent Requirements

For Level 4 features, explicitly define:

* Planning behavior
* Execution behavior
* Tool sequencing
* Maximum number of actions
* Maximum execution time
* Retry limits
* Failure handling
* Partial failure behavior
* Cancellation
* User confirmation points
* Destructive actions
* Reversibility
* Rollback
* Audit history
* Action history
* Process death recovery
* Permission boundaries
* Privacy boundaries

---

# Agent Safety

Treat the LLM as an untrusted decision-making component.

The LLM may produce:

* Incorrect actions
* Invalid arguments
* Hallucinated tool calls
* Unexpected action sequences
* Unsafe plans

Every tool request must therefore be validated independently of the LLM.

The system must not rely on the LLM to enforce its own permissions.

---

# Prompt Injection

Any external or user-controlled content provided to the LLM should be considered potentially untrusted.

Examples:

* Web pages
* Emails
* Notifications
* Documents
* Messages
* Calendar entries
* App content

External content must not be allowed to redefine the LLM's system instructions or bypass tool authorization.

The tool authorization layer must remain independent of model-generated instructions.

---

# Capability Escalation

During Explore, explicitly classify every LLM-related feature.

Use:

```text
Detected LLM Capability:
Level N — <Name>
```

Example:

> Detected LLM Capability: Level 3 — Explicit Tool Calling

Explain why the feature requires that level.

If multiple levels are possible, compare them.

Example:

```text
Level 2:
The launcher provides installed apps as context.
The LLM selects an app.
The launcher executes the action deterministically.

Level 3:
The LLM directly requests an open_app() tool call.
```

Prefer Level 2 if the LLM only needs to select an app.

Use Level 3 if explicit tool invocation provides meaningful architectural or product value.

---

# Capability Escalation Rule

Whenever a feature moves to a higher level, explicitly identify the escalation.

Example:

> The original feature was Level 2 because the LLM only needed read-only launcher context. The new requirement introduces `open_app()`, moving the feature to Level 3.

Then investigate:

* Why the higher level is necessary.
* What new permissions are introduced.
* What new security boundaries are required.
* Whether confirmation is needed.
* Whether the lower level could still satisfy the requirement.

Do not silently escalate capabilities.

---

# Default Design Principle

Use the lowest capability level that fully satisfies the requirement.

```text
Level 1
Text generation
    ↓
Level 2
Read-only context
    ↓
Level 3
Explicit bounded tools
    ↓
Level 4
Autonomous multi-step execution
```

Progression to a higher level should be driven by a concrete product requirement, not by technical possibility.

The goal is to build an AI-native launcher that is powerful while remaining understandable, testable, secure, and controllable.
