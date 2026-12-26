# Performance Report

## 1. Backend / Content Hosting Model
- Because the app has **no custom backend server** (static JSON hosted on GitHub Pages CDN + 100% on-device Room/Maths), 1,000 concurrent users do **not** hit a single application server or database. GitHub Pages serves cached static JSON (`index.json` + `days/*.json`) over HTTPS CDN, and `NetworkObserver` + `selectDatesToDownload` skip already-synced dates.

## 2. Client-Side Performance (Observed)
- **1,000-User Domain Simulation (`Synthetic1000UserCohortTest`):**
  - `avg = 0.96 ms` per 100-question daily generation + 25-question session + scoring + streak
  - `p95 = 1.55 ms`
  - `p99 = 2.07 ms`
- **Large DB Protection:** `QuizRepository.getQuestionsBySubject` is now capped at `50` shuffled questions so Room queries and Quiz UI stay fast even after 30+ days of accumulated questions.
- **Cold-Start Network Efficiency:** `NetworkObserver` skips the sticky initial `onAvailable` event within 1.5s of startup, avoiding duplicate startup HTTP fetches.
