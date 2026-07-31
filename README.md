# Autonomy Launcher

Autonomy is an intentional Android launcher designed to promote mindful phone usage by prompting users to state their intention before unlocking full access to their applications. 

Rather than allowing mindless scrolling, Autonomy introduces positive friction. It asks you what you want to do, classifies your intent using an on-device AI, and manages your access accordingly.

## Features

* **Intent-Driven Access:** The default home screen prompts you with "What is your intention?". Your access to other apps depends on this intention.
* **On-Device LLM Classification (Gemini Nano):** Autonomy utilizes Google's Gemini Nano via the ML Kit GenAI Prompt API for on-device natural language understanding. It classifies intentions as Productive, Unproductive, or Invalid, with a fallback keyword-based classifier if the AI is unavailable.
* **Timed Sessions for Unproductive Usage:** If an intention is classified as "Unproductive" (e.g., browsing social media), the launcher grants access for a limited 10-minute session, tracked by a persistent floating countdown timer overlay.
* **App Drawer with Search:** Swipe left to access an alphabetical, fully searchable list of installed applications. Apps are visually greyed out and disabled while the launcher is locked.
* **Usage Statistics:** Swipe right to view personal usage statistics. It includes an "Unlocks per day" bar chart, daily averages, and total unlocks over the last 10 days, persisted locally using a Room database.
* **Emergency Bypass:** A built-in safety mechanism allows users to instantly unlock the launcher by performing a 5-finger long-tap gesture (hold for 1 second) anywhere on the screen.
* **Three-Screen Navigation:** Smooth horizontal swipe navigation across the Stats screen (left), Intent Entry screen (center/default), and App Drawer (right) using `ViewPager2`.
* **Stitch Design Language:** The app follows a minimal, calming aesthetic with a bespoke color palette (dim surface `#eed5c8`, primary `#47583a`).

## Architecture & Tech Stack

* **Language:** Kotlin
* **UI:** Android Views, Fragments, ViewPager2
* **Database:** Room Database for local event persistence
* **Machine Learning:** `com.google.mlkit:genai-prompt` for Gemini Nano
* **Background Services:** Foreground services with `SYSTEM_ALERT_WINDOW` for the floating countdown timer.

## How to Build the Project

Use the Gradle wrapper to build the debug APK:
```bash
./gradlew assembleDebug
```
The built APK will be located at:
`app/build/outputs/apk/debug/app-debug.apk`

## How to Install the APK

Install the APK onto a connected Pixel device or emulator using ADB:
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```
*(Note: Gemini Nano requires a compatible device like a Google Pixel with the AICore system app up-to-date. On emulators or unsupported devices, it will seamlessly fall back to a keyword-based classifier.)*

## How to Set Autonomy as Default Launcher

1. On your device, go to **Settings**.
2. Navigate to **Apps** > **Default apps** > **Home app**.
3. Select **Autonomy** from the list.
4. Press the Home button, and you will be returned to the Autonomy intention entry screen.

## How to Revert to Your Original Launcher

1. Go to **Settings**.
2. Navigate to **Apps** > **Default apps** > **Home app**.
3. Select **Pixel Launcher** (or your system's default launcher) from the list.
