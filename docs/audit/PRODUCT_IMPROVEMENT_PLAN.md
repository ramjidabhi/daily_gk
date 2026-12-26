# Product Improvement Plan

Based on Phase 1 code inspection and Phase 2 market/competitor research, the following improvements are prioritized before targeting the first 1,000 Gujarati users:

1. **Fix Broken Privacy Policy Link (Critical Play Store Compliance):**
   - Publish `docs/privacy.html` (and `site/privacy.html` or align URL with `PRIVACY_POLICY.md`) so tapping Privacy Policy in Settings never hits a 404.
2. **Fix Dark Mode Hardcoded Colors (High UI/UX):**
   - Replace hardcoded light pastel backgrounds (`BrandAmberBg`, `BrandBlueTintBg`, `BrandPurpleBg`, `Color(0xFFDFF7EB)`, `Color(0xFF0E7A46)`, `Color(0xFF8A5A00)`) in `QuizScreen` and `SettingsScreen` with theme-aware Dark/Light colors so Dark Mode has >= 4.5:1 contrast everywhere.
3. **Fix Notification Localization & Duplicate Startup Sync (Medium Logic):**
   - Wrap `DailyReminderWorker` context with the user's saved `AppLanguage` (`LocaleContextWrapper`) so study reminders match the user's chosen language (GU or EN).
   - Avoid duplicate `refreshRemoteFeed()` triggers on cold start from `NetworkObserver`.
4. **Prevent Empty Quiz Dead-Ends on Revision Screen (Medium Usability):**
   - Disable or show helpful empty-state guidance on `Yesterday` / `Last 7 Days` when `availableDates` has no prior-day records (e.g., Day 1 users).
   - Add clear empty-state guidance cards when `Wrong = 0` or `Bookmarks = 0`.
5. **Subject Practice Cap & Shuffle (Medium Performance/UX):**
   - In `QuizRepository.getQuestionsBySubject`, shuffle and cap or order newest-first so students don't get an unmanageable 200+ question session as the Room DB grows over 30+ days.
6. **Accessibility & Touch Targets (Medium Play Quality):**
   - Ensure interactive pills/buttons meet 48dp minimum touch targets (`minimumInteractiveComponentSize()` / `heightIn(min = 48.dp)`) where appropriate.
