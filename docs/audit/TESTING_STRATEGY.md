# Testing Strategy — 1,000 Gujarati Users Readiness

1. **Unit & Domain Logic Tests (`:app:testDebugUnitTest`):** 29 JUnit tests covering deterministic Maths/Reasoning across 1,000 days, spaced repetition (`1 -> 7 -> 30` days), streak calculation, negative marking (`0`, `-0.25`, `-0.33`), bilingual English/Gujarati sample banks, and incremental GitHub Pages date selection.
2. **Synthetic 1,000-User Cohort Simulation (`Synthetic1000UserCohortTest`):** Automated JVM simulation of 1,000 diverse user profiles (75% Gujarati, 25% English, 30-day date spread, Mock & Practice modes, Option E skips, negative marking).
3. **Python Content Pipeline Tests (`pipeline/tests/test_pipeline.py`):** 10 tests covering config rules (PIB/RBI/Gujarat Info disabled, no AIR), ISRO date extraction, quote matching, `503` retry backoff, option shuffling, blind solver rejection, and 30-day retention.
4. **Static Analysis & Build (`:app:lintDebug`, `:app:assembleDebug`):** Full Android Lint check (`0` errors) and APK packaging.
5. **Real Device Verification (`adb` on `RZCX217NZ3E`):** Streamed install, launch, PID verification, and `logcat -d -s AndroidRuntime:E` crash check.
6. **What Was Not Automated:** Compose UI instrumentation tests (`androidTest`), real WorkManager alarm firing at exact clock times, and live 1,000-user field testing (covered in `REAL_USER_RESEARCH_PLAN.md`).
