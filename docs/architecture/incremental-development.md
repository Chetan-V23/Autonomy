# Incremental Development

## Purpose

The application must evolve through a sequence of small, independently buildable, runnable, testable, and demonstrable increments.

Every completed change should leave the application in a better working state than before.

The preferred development progression is:

```text
Buildable Skeleton
    ↓
Working User Flow
    ↓
More Complete User Flows
    ↓
Persistence
    ↓
Real Integrations
    ↓
LLM Integration
    ↓
LLM Context
    ↓
Tool Calling
    ↓
Agentic Behavior
```

The goal is to avoid large changes that require several future changes before the application becomes functional.

---

# Core Principle

Every OpenSpec change should satisfy:

> Small → Buildable → Testable → Demonstrable → Extendable

Avoid:

> Large → Partially Implemented → Dependent on Future Work → Difficult to Validate

After every completed change:

* The project should compile.
* The application should launch.
* Existing functionality should continue to work.
* The new functionality should be reachable, testable, or demonstrable.
* The architecture should support the next logical increment.

---

# Walking Skeleton First

When starting a new application or subsystem, establish the smallest working implementation first.

For the Android launcher, the initial skeleton should establish only the fundamental architecture:

```text
Android Application
    ↓
Launcher Activity
    ↓
Basic Launcher UI
    ↓
Can Become Default Launcher
    ↓
Can Launch
```

The first milestone should prove that:

* The project builds.
* The application installs.
* The application launches.
* The launcher can be selected as the default launcher.
* The basic launcher UI is displayed.
* The application can recover from normal lifecycle events.

Do not implement advanced features in the initial skeleton.

---

# Vertical Slices

Prefer vertical slices over large horizontal architectural layers.

Avoid:

```text
Build entire database layer
        ↓
Build entire repository layer
        ↓
Build entire domain layer
        ↓
Build entire UI layer
        ↓
Connect everything
```

Prefer:

```text
Small User Capability
        ↓
UI
        ↓
Domain Logic
        ↓
Data Layer
        ↓
Build
        ↓
Run
        ↓
Verify
```

A vertical slice should provide a meaningful capability from the user's perspective whenever practical.

---

# Change Sizing

An OpenSpec change should represent a coherent increment.

Avoid proposals such as:

```text
Build the AI launcher.
```

This is too large.

Prefer:

```text
Create launcher application shell

Add installed-app discovery

Add app drawer

Add app search

Add launcher persistence

Add LLM abstraction

Add real LLM inference

Add launcher context

Add LLM tool calling

Add AI-powered launcher workflows
```

Each change should provide a meaningful increment that can be built and validated independently.

---

# Dependency Ordering

Order changes according to actual dependencies.

For every proposed change, determine:

* What must already exist?
* What does this change introduce?
* What future changes depend on this?
* Can this change be built independently?
* Can this change be tested without future functionality?

The implementation order should follow:

```text
Foundation
    ↓
Basic User Flow
    ↓
Core Functionality
    ↓
Persistence
    ↓
External Integration
    ↓
Advanced Functionality
```

Do not introduce references to components that only exist in future unfinished changes.

---

# Buildability Requirement

Every OpenSpec proposal must explain how the application remains buildable after implementation.

The proposal should establish:

* How the project compiles.
* How the application launches.
* How the feature is accessed.
* How the feature is tested.
* What happens when dependencies are unavailable.

A feature must not depend on future work merely to compile.

---

# Temporary Implementations

Temporary implementations are encouraged when they allow incremental development.

Examples:

```text
FakeLLMProvider
MockLauncherRepository
InMemoryConversationStore
StaticAppDataSource
FakeToolExecutor
```

Temporary implementations must:

1. Be behind a stable interface.
2. Be clearly identified as temporary.
3. Have a clear replacement path.
4. Not leak into unrelated architecture.
5. Be replaceable without major refactoring.

For example:

```text
LLMProvider
    ↓
FakeLLMProvider
```

can later become:

```text
LLMProvider
    ↓
LocalLLMProvider
```

The application architecture should not need to be redesigned when the real implementation arrives.

---

# Fake Implementations

Use fakes when the real dependency is not yet available.

Examples:

## LLM

```text
LLMProvider
    ↓
FakeLLMProvider
    ↓
Deterministic Responses
```

The UI and application logic can be implemented before real model inference exists.

## Network Backend

```text
Repository
    ↓
FakeDataSource
```

Later:

```text
Repository
    ↓
RemoteDataSource
```

## Android System APIs

Wrap Android APIs behind narrow interfaces when practical.

Example:

```text
AppLauncher
    ↓
AndroidAppLauncher
```

Tests can use:

```text
AppLauncher
    ↓
FakeAppLauncher
```

This allows application logic to be tested without requiring the complete Android environment.

---

# Feature Flags

If a feature is too large to expose completely, introduce it progressively.

Possible approaches:

* Feature flags
* Developer settings
* Debug screens
* Internal-only UI
* Disabled-by-default capabilities

Example:

```text
Iteration 1:
LLM engine exists.
Accessible only through a debug AI screen.

Iteration 2:
LLM can access launcher context.

Iteration 3:
LLM can invoke one safe tool.

Iteration 4:
AI functionality becomes accessible through launcher search.
```

Do not expose incomplete capabilities as production-ready functionality.

---

# Recommended Launcher Evolution

The following is an example roadmap, not a mandatory implementation plan.

The actual OpenSpec roadmap should be determined by the current codebase and product requirements.

## Milestone 0 — Project Foundation

Establish:

* Kotlin Android project
* Build configuration
* Application module
* Dependency management
* Minimal architecture
* Build verification
* Basic application startup

Result:

```text
Build → Install → Launch
```

---

## Milestone 1 — Launcher Skeleton

Add:

* Launcher Activity
* Launcher intent filters
* Basic home screen
* Default launcher support
* Basic lifecycle handling

Result:

```text
User can select the app as default launcher
and see a basic working home screen.
```

---

## Milestone 2 — App Discovery

Add:

* Installed application discovery
* Application domain model
* Application display
* Application launching

Result:

```text
User can see installed apps
and launch an application.
```

---

## Milestone 3 — App Drawer

Add:

* App drawer UI
* Application listing
* Navigation
* Empty states
* Error states

Result:

```text
User can browse installed applications.
```

---

## Milestone 4 — Search

Add:

* Search UI
* Application filtering
* Search result selection
* Application launching

Result:

```text
User can quickly find and launch an application.
```

---

## Milestone 5 — Persistence

Add only the persistence required by actual product behavior.

Possible examples:

* Favorites
* Home screen configuration
* User preferences
* Launcher layout

Result:

```text
User configuration survives launcher restarts.
```

---

## Milestone 6 — LLM Abstraction

Introduce:

```text
LLMProvider
```

with a fake implementation.

Add:

* LLM provider interface
* Fake provider
* Basic conversation UI
* Loading state
* Error state
* Cancellation if required

Result:

```text
The application has a functioning AI experience
without requiring a production LLM.
```

The launcher must remain fully functional if the LLM is unavailable.

---

## Milestone 7 — Real LLM Integration

Replace or extend the fake provider with the actual inference implementation.

Determine:

* Local vs remote inference
* Model lifecycle
* Model loading
* Memory usage
* Battery impact
* Streaming
* Cancellation
* Timeouts
* Errors
* Model unavailable state

Result:

```text
The application can perform real LLM inference.
```

---

## Milestone 8 — Launcher Context

Introduce narrowly scoped launcher context.

Examples:

* Installed applications
* Favorites
* Recent applications
* Launcher configuration

Expose only the context required by actual features.

Result:

```text
The LLM can reason about relevant launcher state.
```

This represents a Level 2 LLM capability.

---

## Milestone 9 — Tool Calling

Introduce a narrow tool boundary.

Start with one safe, deterministic capability.

Example:

```text
search_apps(query)
```

Then consider:

```text
open_app(packageName)
```

Each tool should be introduced as its own incremental capability where practical.

Result:

```text
The LLM can request explicitly defined launcher actions.
```

This represents a Level 3 LLM capability.

---

## Milestone 10 — Agentic Behavior

Only after the underlying launcher, LLM, context, and tool layers are stable should the application introduce:

* Multi-step planning
* Tool sequencing
* User confirmation
* Failure recovery
* Cancellation
* Action history
* Rollback where possible

Result:

```text
The LLM can complete multi-step tasks
through controlled tools.
```

This represents a Level 4 LLM capability.

---

# OpenSpec Proposal Requirements

Every OpenSpec proposal should identify:

## Current State

What currently works.

## Goal

What this change adds.

## Dependencies

What must already exist.

## Increment

The new capability delivered by this change.

## Buildable State

What the application can do after implementation.

## Verification

How to verify:

* Build success
* Application startup
* Existing functionality
* New functionality

## Future Extension

What later work may build upon this change.

Future functionality should not be implemented prematurely unless it is required by the current increment.

---

# Explore Requirement

During Explore, determine the smallest buildable increment that proves the feature works.

Ask:

> What is the smallest meaningful capability we can build and verify now?

If a feature is too large to implement as one buildable increment, decompose it into multiple OpenSpec changes.

Decompose by independently buildable capabilities, not by technical layers or file boundaries.

Prefer:

```text
User-visible capability A
        ↓
Build + Verify

User-visible capability B
        ↓
Build + Verify

User-visible capability C
        ↓
Build + Verify
```

over:

```text
Database layer
        ↓
Repository layer
        ↓
Domain layer
        ↓
UI layer
        ↓
Integration
```

---

# Definition of Done

A change is complete when:

1. The project builds successfully.
2. The application launches successfully.
3. Existing functionality continues to work.
4. The new capability is integrated into the application.
5. The capability can be manually demonstrated or automatically tested.
6. The architecture provides a clean extension point for subsequent work.

The definition of done is not:

> The code for the feature exists.

The definition of done is:

> The application is in a better, working state than before the change.

---

# Final Principle

The application should grow through a sequence of stable states:

```text
State 0
Buildable Skeleton
        ↓
State 1
Basic Launcher
        ↓
State 2
Working App Discovery
        ↓
State 3
Searchable Launcher
        ↓
State 4
Persistent Launcher
        ↓
State 5
LLM-Enabled Launcher
        ↓
State 6
Context-Aware Launcher
        ↓
State 7
Tool-Enabled Launcher
        ↓
State 8
Agentic Launcher
```

Every transition should be:

```text
Buildable
    +
Runnable
    +
Testable
    +
Demonstrable
    +
Extendable
```

The application should never require several future OpenSpec changes before it becomes functional again.
