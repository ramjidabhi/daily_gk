# Security & Privacy Audit

## 1. Secrets & Credentials
- **Pass:** `GEMINI_API_KEY` is stored exclusively in GitHub Actions Secrets (`${{ secrets.GEMINI_API_KEY }}`) in `.github/workflows/daily_questions.yml`. Zero API keys, tokens, or passwords exist in Android source code, `strings.xml`, `gradle.properties`, or `pipeline/config.json`.
- **Pass:** Release keystore credentials are read from gitignored `keystore.properties` (`app/build.gradle.kts`).

## 2. Network & Transport Security
- **Pass:** `RemoteFeedSync.kt` enforces `baseUrl.startsWith("https://")` before making any `HttpURLConnection` request to `ramjidabhi.github.io/daily_gk/`.
- **Pass:** No cleartext HTTP traffic is enabled in `AndroidManifest.xml`.

## 3. Permissions & Data Storage
- **Minimal Permissions:** Only `INTERNET`, `ACCESS_NETWORK_STATE`, and `POST_NOTIFICATIONS` (runtime-requested on Android 13+ in `SettingsScreen.kt`). No location, contacts, camera, microphone, or storage permissions.
- **Offline Privacy:** Room (`quiz_app.db`) and DataStore store only quiz questions, scores, bookmarks, and reminder preferences locally. Zero analytics SDKs, zero ad SDKs, zero user accounts.
- **Backup:** `allowBackup="true"` with `backup_rules.xml` and `data_extraction_rules.xml` configured for Android Auto Backup.

## 4. Play Store Compliance Issue Found & Fixed
- **Issue (`BUG-01`):** Settings → Privacy Policy pointed to `https://ramjidabhi.github.io/daily_gk/privacy.html`, which did not exist (404). Fixed by publishing `site/privacy.html` and `docs/privacy.html`.
