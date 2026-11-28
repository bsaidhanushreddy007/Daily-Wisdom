# Daily Wisdom Android Widget

A native Android home-screen widget with an offline quote collection, automatic daily rotation, and a manual refresh control.

## Build the APK
1. Open this folder in Android Studio (Hedgehog or newer).
2. Allow Gradle sync to download the Android Gradle Plugin and dependencies.
3. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. Find the debug APK at `app/build/outputs/apk/debug/app-debug.apk`.

## Install and add the widget
1. Install `app-debug.apk` on your Motorola Edge 50 Neo.
2. Long-press an empty area of the home screen.
3. Choose **Widgets**, find **Daily Wisdom**, and drag it onto the home screen.
4. Resize it to approximately 4 × 2 cells. Exact physical size depends on your launcher grid.

## Behaviour
- Quotes are bundled in the app; no internet permission is declared.
- The daily quote is deterministic by local epoch day.
- Tap the circular refresh glyph to advance to another quote.
- Tap the rest of the widget to open the app.
- The launcher controls the widget's final rendered dimensions.

This is a source project, not a precompiled APK. It must be built with Android Studio/Android SDK.
