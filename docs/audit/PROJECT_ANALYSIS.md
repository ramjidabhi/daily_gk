# Project Analysis — Gujarat Exam Quiz (`daily_gk`)

## 1. Overview
- **Application ID:** `com.gujaratexam.quiz`
- **Target Audience:** Gujarat government exam aspirants (GPSC, GSSSB, CCE, Talati, Junior Clerk, PSI, Constable, TET/TAT).
- **Platform & SDK:** Native Android (Kotlin, Jetpack Compose, Material 3), `minSdk = 26`, `targetSdk = 36`, `compileSdk = 36`, `versionCode = 2`, `versionName = "0.2.0"`.
- **Languages:** Bilingual Gujarati (`values-gu/strings.xml`, primary) and English (`values/strings.xml`), switchable at runtime without login or ads.
- **Offline-First Design:** 70 daily Maths & Reasoning questions generated deterministically on-device (`MathReasoningEngine`), 80 rotated offline static GK questions (`SampleQuestionBank` + `ExtendedGkBank`), 10 sample Current Affairs questions, plus a GitHub Pages JSON feed (`RemoteFeedSync`) cached permanently in Room.

## 2. Tech Stack & Dependencies
| Layer | Technology |
|---|---|
| UI | Jetpack Compose BOM, Material 3, Material Icons Extended, Navigation Compose |
| State & Lifecycle | ViewModel (`AppViewModel`), `StateFlow`, `collectAsStateWithLifecycle`, Coroutines |
| Local Database | Room (`QuizDatabase` v2 with `MIGRATION_1_2`, 4 entities, KSP) |
| Preferences | Jetpack DataStore Preferences (`UserPreferences`) |
| Background Work | AndroidX WorkManager (`DailyReminderWorker`, `ReminderScheduler`) |
| Audio | Android `TextToSpeech` (`GujaratiTtsHelper`, `gu-IN` / `en-IN`) |
| Network | `HttpURLConnection` (`RemoteFeedSync`) + `ConnectivityManager.NetworkCallback` (`NetworkObserver`) |
| Backend / Pipeline | Python 3.12 (`requests`, `beautifulsoup4`, `google-genai`), GitHub Actions cron (`6:17 AM` & `7:47 AM IST`), GitHub Pages static JSON |

## 3. How the App Works (User Perspective)
1. **First Launch:** User sees `LanguagePickerScreen` (ગુજરાતી / English) in Light Mode. Selection is persisted in DataStore and updates `LocaleContextWrapper` + Room's unstarted daily questions.
2. **Home Tab:** Displays daily streak hero card, pending spaced-repetition due-review banner, progress bar (`0/6` to `6/6` daily topics), "Last updated" sync status pill, resume card if an unfinished quiz exists, and 6 topic-wise daily cards (Arithmetic, % & Interest, Ratio/Work/Area, Reasoning, General Knowledge, Current Affairs).
3. **Practice Tab:** Quick Quiz (`10`, `25`, `50`), 5 Maths/Reasoning topic drills (`15` questions each), and By-Subject practice (Maths, GK, CA).
4. **Revision Tab:** Spaced-repetition Due Review (1→7→30 days), Wrong History, Bookmarks, Yesterday, Last 7 Days, and By-Date archives.
5. **Settings Tab:** Language switcher, Light/Dark/System theme + Large Text toggle, Gujarati/English TTS test & voice settings, 3 customizable Daily Study Reminder slots (Morning, Afternoon, Night), Mock Test mode, Negative Marking (`0`, `-0.25`, `-0.33`), Timer toggle, Privacy Policy link, AI/non-gov disclaimers, and official source links.
6. **Quiz & Result Screens:** Supports Practice Mode (instant feedback + 3-step Amber Hint + source quote) and Mock Test Mode (Option E "Not Attempted" with 0 negative mark, 5-column Question Palette sheet, timer, audio reader, bookmark, report-question email), followed by `ResultScreen` with net score, streak update, WhatsApp/system share, Practice Wrong, and expandable "Review All Answers".
