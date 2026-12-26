# Professional UI Redesign Proposal

To elevate the app from a strong prototype to a production-grade 1,000-user release without adding bloat or breaking existing flows:

1. **Theme-Adaptive Semantic Colors (`Theme.kt`):**
   - Replace static light-only globals (`BrandAmberBg`, `BrandAmberText`, `BrandBlueTintBg`, `BrandPurpleBg`) with theme-aware helper/surface tokens (using `isSystemInDarkTheme()` / `GujaratQuizTheme` dark vs light values) so Amber Step Hints, Option E badges, Green TTS Ready pills, and Reminder Slot cards look crisp in **both Light Mode and Dark Mode**.
   - Use `MaterialTheme.colorScheme.primary` (instead of hardcoded `BrandBlue`) for dark-surface borders and selected states in `QuizScreen`.

2. **Smart Empty-State Guards (`RevisionScreen.kt`):**
   - Disable `Yesterday` when no questions exist for yesterday (`availableDates` check), and show clear Gujarati/English helper text ("આવતીકાલથી ઉપલબ્ધ થશે / Available after Day 1") instead of opening an empty quiz screen.
   - Show friendly empty-state guidance for `Wrong = 0` and `Bookmarks = 0`.

3. **48dp Touch-Target Compliance (`QuizScreen.kt`, `SettingsScreen.kt`):**
   - Add `minimumInteractiveComponentSize()` / `heightIn(min = 48.dp)` on interactive pills (`Listen/Stop`, `Step Hint`) and `ReminderSlotCard` time-picker chips.

4. **Working Hosted Privacy Policy (`site/privacy.html` & `docs/privacy.html`):**
   - Add a clean, mobile-friendly bilingual HTML Privacy Policy page at `site/privacy.html` (deployed to GitHub Pages `https://ramjidabhi.github.io/daily_gk/privacy.html`) and `docs/privacy.html` so Settings → Privacy Policy loads with HTTP 200.
