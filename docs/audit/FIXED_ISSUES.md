# Fixed Issues Log

1. **BUG-01 (High):** Created `site/privacy.html` and `docs/privacy.html` so Settings → Privacy Policy (`https://ramjidabhi.github.io/daily_gk/privacy.html`) no longer 404s once pushed to GitHub Pages.
2. **BUG-02 (High):** Added theme-adaptive `LocalQuizColors` in `Theme.kt` and updated `QuizScreen.kt` & `SettingsScreen.kt` so Dark Mode has proper contrast on Step Hints, Option E, TTS status badges, and Reminder Slot cards.
3. **BUG-03 (Medium):** Wrapped `DailyReminderWorker` context with `LocaleContextWrapper` using `settings.appLanguage.tag` so study notifications match the user's chosen language (GU or EN).
4. **BUG-04 (Medium):** Added Day-1 empty-state guards in `RevisionScreen.kt` so `Yesterday` and `Last 7 Days` disable cleanly with helpful text when no prior-day records exist.
5. **BUG-05 (Medium):** Capped `QuizRepository.getQuestionsBySubject` at `50` shuffled questions so By-Subject sessions stay fast as the Room DB grows.
6. **BUG-06 (Low):** Added a 1.5s startup debounce in `NetworkObserver.kt` so cold-start sticky network callbacks do not trigger duplicate `refreshRemoteFeed()` calls.
