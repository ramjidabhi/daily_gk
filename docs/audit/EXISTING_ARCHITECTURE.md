# Existing Architecture — Gujarat Exam Quiz

## 1. Android App Architecture (Single-Activity MVVM + Repository)

```
MainActivity (Edge-to-Edge, LocaleContextWrapper, NetworkObserver)
  └── QuizNavHost (4 Bottom Tabs: HOME, PRACTICE, REVISION, SETTINGS + QUIZ, RESULT)
        └── AppViewModel (StateFlow: settings, homeTopics, streak, revisionOverview, syncState, quizState)
              ├── UserPreferences (Jetpack DataStore: language, theme, mock, negMark, reminders, savedProgress, topicScores)
              ├── ReminderScheduler -> WorkManager -> DailyReminderWorker
              └── QuizRepository
                    ├── MathReasoningEngine (70/day deterministic generator)
                    ├── SampleQuestionBank + ExtendedGkBank (80 GK + 10 CA fallback)
                    ├── RemoteFeedSync -> GitHub Pages (index.json + days/YYYY-MM-DD.json)
                    └── QuizDatabase (Room v2)
                          ├── QuestionEntity (questions)
                          ├── DailySetEntity (daily_sets)
                          ├── AttemptEntity (attempts)
                          └── QuestionStateEntity (question_states: bookmark + spaced repetition)
```

## 2. Backend Content Pipeline (Serverless GitHub Actions + GitHub Pages)

```
GitHub Actions Cron (00:47 UTC / 6:17 AM IST + 02:17 UTC / 7:47 AM IST conditional retry)
  └── pipeline/main.py
        ├── sources/fetcher.py (ISRO + TDB enabled; PIB/RBI/Gujarat Info disabled)
        ├── generator.py (Gemini 3.5 Flash Lite via GEMINI_API_KEY secret -> GU + EN JSON)
        ├── validator.py (Exact quote check in source text, duplicate & option checks)
        ├── blind solver (2nd Gemini call without answer -> reject on disagreement)
        └── publish.py (Retain 30 days in site/days/*.json + index.json + latest.json)
              └── actions/deploy-pages@v4 -> https://ramjidabhi.github.io/daily_gk/
```

## 3. Navigation Graph
- `Routes.HOME` (Bottom Bar)
- `Routes.PRACTICE` (Bottom Bar)
- `Routes.REVISION` (Bottom Bar)
- `Routes.SETTINGS` (Bottom Bar)
- `Routes.QUIZ` (Full-screen quiz session; Back triggers Exit Confirmation dialog)
- `Routes.RESULT` (Replaces `Routes.QUIZ` via `popUpTo(Routes.QUIZ) { inclusive = true }`)
