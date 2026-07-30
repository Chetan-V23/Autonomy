## Why

Autonomy is a new Android launcher designed to promote intentional phone usage. Before any features can be built — LLM classification, app drawer, stats tracking — the project needs a foundational Android application that can be installed, launched, and selected as the default home screen launcher. Without this skeleton, no subsequent change has a codebase to build on.

## What Changes

- Create a new Kotlin Android project targeting Pixel devices
- Add a `LauncherActivity` with the `HOME` and `DEFAULT` category intent filters so the app can be registered as the device's default launcher
- Display a minimal placeholder screen (the "What is your intention?" headline) to confirm the launcher is functioning
- Configure Gradle build with minimum SDK, target SDK, and Kotlin dependencies
- Establish the base application class and manifest configuration
- Handle basic Android lifecycle events (home button press, back button, configuration changes)

## Capabilities

### New Capabilities

- `launcher-shell`: The foundational Android launcher registration — manifest intent filters, launcher activity, basic lifecycle handling, and the ability to be selected as the default home screen

### Modified Capabilities

_None — this is a greenfield project._

## Impact

- **New project**: Entire Android project created from scratch — Gradle build files, AndroidManifest.xml, Application class, LauncherActivity
- **Dependencies**: Kotlin, AndroidX AppCompat, Material 3 components
- **Devices**: Targeting Pixel devices (API 33+ / Android 13+)
- **No existing code affected**: Greenfield project
