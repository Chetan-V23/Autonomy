## 1. Project Setup

- [x] 1.1 Create the Android project directory structure: `app/src/main/java/com/autonomy/launcher/`, `app/src/main/res/`, etc.
- [x] 1.2 Create the root `settings.gradle.kts` and root `build.gradle.kts` with Android Gradle Plugin and Kotlin plugin
- [x] 1.3 Create `gradle/libs.versions.toml` version catalog with AndroidX, Material 3, and Kotlin dependencies
- [x] 1.4 Create `app/build.gradle.kts` with `minSdk = 33`, `targetSdk = 35`, `applicationId = "com.autonomy.launcher"`, and Kotlin configuration
- [x] 1.5 Add Gradle wrapper files (`gradle/wrapper/gradle-wrapper.properties`, `gradlew`, `gradlew.bat`)

## 2. Application Foundation

- [x] 2.1 Create `AndroidManifest.xml` with the application entry, LauncherActivity declaration, and HOME + DEFAULT intent filters
- [x] 2.2 Create `AutonomyApplication.kt` — the base Application class
- [x] 2.3 Configure LauncherActivity with `launchMode="singleTask"`, `stateNotNeeded="true"`, and appropriate task affinity

## 3. Theme & Design System

- [x] 3.1 Create `res/values/colors.xml` with the Stitch color palette (primary `#47583a`, surface-dim `#eed5c8`, on-surface `#261911`, etc.)
- [x] 3.2 Create `res/values/themes.xml` with a Material 3 theme using the Stitch colors and Nunito Sans font
- [x] 3.3 Add Nunito Sans font files to `res/font/` and create the font family XML

## 4. Home Screen UI

- [x] 4.1 Create `activity_launcher.xml` layout with the "Autonomy" header (spa icon + app name), "What is your intention?" headline, text input field, and Submit button matching the Stitch mockup
- [x] 4.2 Create `LauncherActivity.kt` with `onCreate` that sets the layout and configures the window (edge-to-edge, status bar styling)

## 5. Launcher Lifecycle

- [x] 5.1 Handle `onNewIntent` in LauncherActivity (home button pressed while already visible or from another app)
- [x] 5.2 Override `onBackPressed` to prevent navigating away from the launcher
- [x] 5.3 Verify the activity survives configuration changes without crashing

## 6. Verification

- [x] 6.1 Run `./gradlew assembleDebug` and confirm the build succeeds
- [x] 6.2 Document in a README how to install the APK, set Autonomy as the default launcher, and how to revert to the original launcher
