# Autonomy Launcher

Autonomy is an Android launcher designed to promote intentional phone usage by prompting users to state their intention before unlocking app access.

This is a Kotlin-based Android project.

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

## How to Set Autonomy as Default Launcher

1. On your device, go to **Settings**.
2. Navigate to **Apps** > **Default apps** > **Home app**.
3. Select **Autonomy** from the list.
4. Press the Home button, and you will be returned to the Autonomy intention entry screen.

## How to Revert to Your Original Launcher

1. Go to **Settings**.
2. Navigate to **Apps** > **Default apps** > **Home app**.
3. Select **Pixel Launcher** (or your system's default launcher) from the list.
