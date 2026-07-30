# Project Development Rules

## OpenSpec Explore

When using OpenSpec Explore:

1. Inspect the relevant codebase before asking questions.
2. Do not ask questions that can be answered by inspecting the repository.
3. Ask precise, concrete questions one at a time.
4. Identify the highest-impact unresolved decision first.
5. Challenge assumptions when they create architectural risk.
6. Explicitly distinguish confirmed decisions from assumptions.
7. Prefer the smallest buildable vertical slice.
8. Every OpenSpec change must leave the application buildable and runnable.
9. Do not create changes that depend on future unfinished changes to compile.
10. Prefer walking skeleton → vertical slices → advanced features.
11. Before proposing, identify the smallest meaningful increment.
12. For LLM features, classify the capability as Level 1–4.
13. Prefer the lowest LLM capability level that satisfies the requirement.
14. Never give the LLM unrestricted Android/device access.
15. Put LLM actions behind explicit, validated tools.
16. Require user confirmation for destructive or sensitive actions.

## OpenSpec Propose

When using OpenSpec Propose

Every spec must:

- Build successfully.
- Launch successfully.
- Preserve existing functionality.
- Make the new capability demonstrable or testable.
- Provide a clean foundation for subsequent work.


## For References, go to the below files 
About incremental Development during propose 
- docs/architecture/incremental-development.md

About LLM capability levels during explore
- docs/architecture/llm-capability-levels.md