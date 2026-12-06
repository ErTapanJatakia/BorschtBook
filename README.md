# BorschtBook

**БорщБук · Your offline Russian cookbook**

BorschtBook is an offline-first Android cookbook focused on practical home cooking and traditional Russian recipes.

## V1 product scope

- Native Android application built with Kotlin and Jetpack Compose
- Russian (`ru-RU`) default with English (India, `en-IN`) interface toggle
- Nine traditional recipes: borscht, pelmeni, blini, shchi, syrniki, okroshka, beef stroganoff, rassolnik and cabbage pirozhki
- Offline bilingual search across recipe titles, descriptions and ingredients
- Localized category filters for soups, main dishes, baked dishes and breakfast
- Ingredient checklists and automatic serving-size scaling
- On-device persistence for language preference, serving sizes and checked ingredients
- Localized ingredient units and decimal separators
- Sequential cooking instructions and in-app countdown timers
- Native adaptive launcher branding with a legacy icon fallback
- Phone and tablet-friendly responsive content width
- Offline-first: recipe content is bundled with the app; no account or network connection is required
- Free-only development and release infrastructure

## V1 principles

1. Recipes remain readable without an internet connection.
2. Ingredient quantities scale predictably with servings.
3. Cooking steps are clear, sequential and accessible.
4. No paid APIs, subscriptions, cloud services or unnecessary runtime permissions.
5. User data stays on-device.

## Build

The Android project uses Gradle, JDK 17 and Android Gradle Plugin. The GitHub Actions workflow runs a debug assembly and unit tests on pushes and pull requests to `main`.

## Release

- Application ID: `com.borschtbook.app`
- Initial version: `1.0.0 (versionCode 1)`
- Store target: RuStore
- Signing: independent release keystore; credentials must be stored only in GitHub Actions secrets and never committed.
- Signed APK workflow: Actions → Android Release → Run workflow (manual only).
- Required repository secrets: `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` and `ANDROID_KEY_PASSWORD`.
- Release output: `BorschtBook-Android-v1.0.0` workflow artifact (14-day retention).

## License

All Rights Reserved. No permission is granted to copy, modify, distribute, or use this software without prior written authorization.
