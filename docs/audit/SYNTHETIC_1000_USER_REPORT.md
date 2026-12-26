# Synthetic 1,000-User Cohort Report

- **Test Class:** `Synthetic1000UserCohortTest.simulate1000DiverseGujaratiUsersEndToEnd`
- **Important Honesty Note:** This is a **synthetic JVM domain simulation**, NOT 1,000 real human participants.

## Cohort Breakdown (1,000 Simulated Users)
- **Language Split:** 750 Gujarati (`75%`), 250 English (`25%`)
- **Date Spread:** 30 consecutive days (`dayOffset = userId % 30`)
- **Exam Rules Mix:** Equal split across `0.0`, `-0.25`, and `-0.33` negative marking; ~15% Option E skips
- **Sync State Mix:** 50% already synced (`0` redundant downloads), 50% fresh/offline (`2` days selected)

## Observed Results
- **Users Simulated:** `1,000`
- **Total Questions Generated & Served:** `100,000` (`100/user`)
- **Total Option Attempts:** `21,240`
- **Total Option E Skips:** `3,760`
- **Failures / Invariant Violations:** `0`
- **Client Domain Latency:** `avg = 0.96 ms`, `p95 = 1.55 ms`, `p99 = 2.07 ms`
