# Release Readiness Checklist (First 1,000 Gujarati Users)

- [x] **No Login / No Ads / Zero Secrets in App:** Verified in `SECURITY_AUDIT.md`.
- [x] **Privacy Policy Hosted (`site/privacy.html`, `docs/privacy.html`):** Created; live once pushed to `main`.
- [x] **All 29 Android Unit Tests Pass (`0` failures, `0` skipped):** Verified (`Synthetic1000UserCohortTest` included).
- [x] **All 10 Python Pipeline Tests Pass (`0` failures):** Verified.
- [x] **Android Lint (`0` errors) & APK Build:** Verified.
- [x] **Real Device Launch (`RZCX217NZ3E`):** Installed and launched cleanly (`0` crashes).
- [ ] **GitHub Push (`git pull --rebase && git push`):** User to push updated `pipeline/`, `site/privacy.html`, and `docs/`.
- [ ] **Google Play Closed Testing (12 testers × 14 days):** Follow `docs/PLAY_RELEASE_GUIDE.md` using a signed `.aab` (`./gradlew bundleRelease`).
