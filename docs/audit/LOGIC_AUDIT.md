# Business Logic Audit

## 1. Scoring & Negative Marking (`QuizScorer.kt`)
- **Verified Logic:** `netScore = correct - (wrong * negativeMarkPerWrong)`. Option E (`OPTION_NOT_ATTEMPTED = -1`) is removed from `answersCorrect`, so skipped questions incur `0` negative mark and increment `skipped`.
- **Unit Test Coverage:** `QuizScorerTest` (2 tests) verifies exact positive, negative (`-0.25`, `-0.33`), and skipped counts.

## 2. Spaced Repetition (`SpacedRepetition.kt`)
- **Verified Logic:** Wrong answer resets `reviewStage = 0` and schedules `today + 1 day`. Subsequent correct answers advance `1 -> 7 -> 30` days (`reviewStage` 1, 2, 3) and clear `nextReviewDate` once mastered.
- **Unit Test Coverage:** `SpacedRepetitionTest` (5 tests) covers all transitions and wrong-again reset.

## 3. Daily Streak (`StreakCalculator.kt`)
- **Verified Logic:** Counts consecutive completed dates ending at `today` (if `today` done) or `yesterday` (if `today` pending, preserving active streak until midnight). Completing any daily topic marks `setNumber = 1` completed for `today`.
- **Unit Test Coverage:** `StreakCalculatorTest` (5 tests) verifies streak continuity, gap reset, and longest streak.

## 4. Deterministic Maths & Reasoning (`MathReasoningEngine.kt`)
- **Verified Logic:** Generates 70 questions/day (`15` Arithmetic, `15` %/Interest, `20` Ratio/Work/Area, `20` Reasoning) across 40+ templates using `LocalDate` as seed. Guarantees 4 unique options per question in both Gujarati and English.
- **Unit Test Coverage:** `MathReasoningEngineTest` (6 tests) covers 1,000 consecutive days for uniqueness, non-blank text, and deterministic repeatability.

## 5. Topic & Subject Session Logic
- **Issue Found (`BUG-05`):** `QuizRepository.getQuestionsBySubject` had no cap, risking 300+ question sessions after 30 days of GitHub sync. Fixed in Phase 6 by capping at 50 newest/shuffled questions.
- **Issue Found (`BUG-04`):** `RevisionScreen` allowed launching `Yesterday` with 0 questions on Day 1. Fixed in Phase 6.
