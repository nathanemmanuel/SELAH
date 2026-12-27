# SELAH

SELAH is a calm, accountable prayer companion for Android. It supports timed prayer sessions, custom prayer points, a local Bible verse companion, shared-prayer meeting setup, custom chime choices, and a home-screen widget.

## Build

Requirements:
- Android Studio with Android SDK 35
- JDK 17

From the project root:

- Windows: `gradlew.bat assembleDebug`
- macOS/Linux: `./gradlew assembleDebug`

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Feature status

- Prayer interval and countdown: local MVP
- Prayer-point editing: local/shared preferences
- Bible keyword search: bundled curated sample verses
- Corporate prayer links: local UI; production join/accept/reject requires Firebase or another backend
- Push notifications: notification permission configured; scheduled alarms and cloud push require platform services
- Custom audio chimes: in-app preference UI; add bundled audio assets for playback
- Home-screen widget: Glance widget included
