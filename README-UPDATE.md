# Daily Wisdom 2.0 repository update

This update preserves the existing package ID (`com.dailywisdom.widget`) so it can update the installed app when Android accepts the signing key. It replaces the old quote rotation with a 400-entry original motivational library.

## Features
- 400 original two-sentence motivational quotes across Discipline, Ambition, Resilience, Courage, Focus, Growth, Self-Respect and Purpose.
- Quotes are credited to `Daily Wisdom Original`, not falsely attributed to public figures.
- App opens directly to the full quote library. Search, add, edit and delete quotes.
- Import JSON arrays / `{ "quotes": [...] }` or CSV with columns `text,author,category`.
- Export your current library as JSON.
- Widget has a translucent glass-style surface, bright readable text, no refresh control, and advances by local calendar day.
- The widget opens the app when tapped.

## Add to your repository
Replace the existing root files with the matching files in this package:
`MainActivity.kt`, `DailyWisdomWidget.kt`, `Quote.kt`, `AndroidManifest.xml`, `widget_daily_wisdom.xml`, `daily_wisdom_widget_info.xml`, `strings.xml`, `widget_card.xml`, `build.gradle.kts`, `.github/workflows/build.yml`.
Add `QuoteStore.kt`, `widget_glass.xml`, `app_build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, and `quotes.json`.

The workflow expects the files in the repository root, matching your current repository layout. It creates the conventional `app/src/main/...` structure during CI and builds the APK. `build.yml` must be placed at `.github/workflows/build.yml`.

## Import format
```json
[
  {"text":"Your original quote goes here.","author":"Your name","category":"DISCIPLINE"}
]
```
CSV header: `text,author,category`.
