# Contributing to Lumina

Thank you for your interest in contributing to **Lumina**!

## Development Guidelines

1. **Fork & Branch:** Fork `exexevil/Lumina-wall` and create a focused feature or bugfix branch from `main`.
2. **Code Style:**
   - Follow standard Kotlin official coding conventions (`kotlin.code.style=official` in `gradle.properties`).
   - Keep Jetpack Compose UI consistent with `LuminaTheme` and `LocalGlassTokens` — avoid hardcoded colors inside composables.
   - Maintain a minimum `48dp` touch target and meaningful `contentDescription` on interactive UI elements.
   - Add `Modifier.testTag(...)` using `snake_case` on new interactive controls.
3. **Architecture & Scope:**
   - Keep UI logic in ViewModels (`StateFlow`) and data/system work in repositories and `BlurEngine` / `WallpaperApplier` on background dispatchers.
   - Do not modify original user photos when adding image processing features.
   - Keep the Blur Studio focused strictly on blur customization.
4. **Secrets & Keystores:**
   - Never commit `.env`, API keys, `debug.keystore`, or release `.jks` keystores.

## Before Opening a Pull Request

Verify that unit tests and the debug build pass locally:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

Describe what changed, why it was needed, and how it was tested in your pull request description.
