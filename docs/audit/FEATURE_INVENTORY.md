# Feature Inventory — Gujarat Exam Quiz

| Feature | Implementation Location | Status | Notes |
|---|---|---|---|
| Bilingual Language Picker (GU / EN) | `LanguagePickerScreen.kt`, `LocaleContextWrapper` | Working | Shown once on first launch; switchable in Settings |
| 6 Topic-Wise Daily Cards (100 Q/day) | `HomeTopicBuilder.kt`, `HomeScreen.kt` | Working | 70 Maths/Reasoning + 20 GK + 10 CA; shows `X / Y` score when done |
| Deterministic On-Device Maths Engine | `MathReasoningEngine.kt` (40+ types) | Working | Seeded by `LocalDate`; bilingual; 4 unique options |
| Offline Static GK Bank (80 Q) + CA (10 Q) | `SampleQuestionBank.kt`, `ExtendedGkBank.kt` | Working | Bilingual GU/EN; date-seeded rotation |
| GitHub Pages Live Feed Sync | `RemoteFeedSync.kt`, `NetworkObserver.kt` | Working | Auto-downloads on startup/network; incremental 30-day cache |
| Daily Streak Counter | `StreakCalculator.kt`, `QuizRepository.kt` | Working | Completing any daily topic keeps streak alive |
| Spaced Repetition (1 -> 7 -> 30 days) | `SpacedRepetition.kt`, `QuestionStateEntity` | Working | Restarts at 1 day if answered wrong again |
| Practice Mode & Mock Test Mode | `QuizScreen.kt`, `AppViewModel.kt` | Working | Mock hides answers until end; supports Option E (0 penalty) |
| Negative Marking (`0`, `-0.25`, `-0.33`) | `QuizScorer.kt`, `SettingsScreen.kt` | Working | Net score shown on `ResultScreen` |
| Question Palette Grid (5-col sheet) | `QuizScreen.kt` | Working | Color-coded Answered / Skipped (E) / Remaining |
| Step Hint (0/3) | `QuizScreen.kt` | Working | Available in Practice Mode; hidden in Mock Mode |
| Gujarati / English TTS Audio Reader | `GujaratiTtsHelper.kt`, `QuizScreen.kt` | Working | Reads question + options; opens Android TTS settings if missing |
| 3-Slot Study Reminders | `ReminderScheduler.kt`, `DailyReminderWorker.kt` | Partial | Notification text uses system locale instead of app language |
| Save & Resume Unfinished Quiz | `UserPreferences.kt`, `HomeScreen.kt` | Working | Persists index, selections, timer, mock state |
| Review All Answers on Result Screen | `ResultScreen.kt` | Working | Expandable list with user choice, correct answer, explanation |
| Report Question via Email | `ReportConfig.kt`, `QuizScreen.kt` | Working | Opens email intent to `sooryavanshi598@gmail.com` |
| Privacy Policy Link in Settings | `SettingsScreen.kt` | Broken (404) | Points to `.../daily_gk/privacy.html` which does not exist yet |
| Automated Daily AI Pipeline | `pipeline/main.py`, `daily_questions.yml` | Working | ISRO + TDB enabled; PIB disabled (403); exact quote + blind solver |
