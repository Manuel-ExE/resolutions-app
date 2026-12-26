# Resolutions

An offline-first native Android goal tracker. Turn a goal with a deadline into small daily actions, check in each day, and see your consistency over time.

## Design
The interface follows the supplied visual reference: pale lavender canvas, elevated white rounded cards, soft shadows, vivid blue selection states, subtle purple/orange accents, compact date strip, and a five-item bottom bar with a prominent central add action.

## Stack
- Kotlin, Jetpack Compose, Material 3
- Room (SQLite) for on-device persistence
- No account, server, or network permission
- Android Gradle Plugin 8.7.3; Kotlin 2.0.21

## Build
Open this repository in Android Studio and let Gradle sync, then run the app configuration on an Android device or emulator. From a terminal, run `./gradlew :app:testDebugUnitTest :app:assembleDebug`. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Languages

The app interface supports English, French, Spanish, Portuguese, Arabic, Hausa, Yoruba, German, Hindi, and Igbo. Yoruba (`yo`) and Igbo (`ig`) are available during onboarding and from the Stats/settings language picker.

## Current scope
- Create resolutions with target dates
- Daily completion check-ins stored locally
- Home dashboard, goals, calendar, and statistics views
- Goal deadlines and check-in counts

## Privacy
Resolution data is stored in the app's private Room database on the device. The app requests no internet permission and has no account or cloud sync.
