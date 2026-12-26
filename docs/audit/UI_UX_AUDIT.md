# UI/UX Audit — Gujarat Exam Quiz

## 1. Visual Design
- **Strengths:** Clean Royal Blue (`#1B3E78`) TopAppBar, crisp white status-bar icons on Royal Blue, rounded `18.dp` cards with subtle elevation, clear Gujarati typography, and high-contrast Light Mode palette (`#F4F6FA` background, `#FFFFFF` cards).
- **Defects Found:**
  1. **Dark Mode Contrast Defects:** `BrandAmberBg` (`0xFFFFF8E1`), `BrandAmberText` (`0xFF7A5200`), `BrandBlueTintBg` (`0xFFEDF3FC`), `BrandPurpleBg` (`0xFFF3EEFF`), and hardcoded green pills (`0xFFDFF7EB` / `0xFF0E7A46`) in `QuizScreen` and `SettingsScreen` do not adapt to Dark Mode.
  2. **QuizScreen `BrandBlue` in Dark Mode:** `BrandBlue` (`0xFF1B3E78`) is used directly for selected option borders and active palette cells; on `#18202E` dark surfaces, `#1B3E78` lacks sufficient contrast compared to `MaterialTheme.colorScheme.primary` (`#8AB4F8` in dark mode).
  3. **Inconsistent `ResultScreen` Vertical Alignment:** Now uses `verticalScroll` (fixed from earlier centered-only layout), so Review All Answers won't clip on small screens.

## 2. Navigation
- **Strengths:** 4-tab Bottom Navigation (`Home`, `Practice`, `Revision`, `Settings`) with `launchSingleTop`, `restoreState`, and `saveState`. `QuizScreen` has a BackHandler confirmation dialog so accidental back presses don't lose progress.
- **Defects Found:**
  - `RevisionScreen` allows tapping `Yesterday` on Day 1 (when no yesterday records exist), leading to an empty quiz screen.

## 3. Gujarati Language Experience
- **Strengths:** Clean Gujarati Unicode across all screens (`values-gu/strings.xml`), full bilingual GU/EN switching, `FlowRow` wrapping on chips/pills so Large Text (`1.18x`) does not overflow.
- **Defects Found:**
  - Background study reminder notifications (`DailyReminderWorker`) use `applicationContext` instead of the user's selected `AppLanguage`, causing English-mode users on Gujarati-system phones (or vice versa) to receive notifications in the wrong language.

## 4. Usability & Accessibility
- **Strengths:** Clear exam-style Option E ("Not Attempted — 0 Negative Mark"), Question Palette grid, 3-step hint, TTS audio reader with fallback to Android voice settings, and explicit offline/sync banners.
- **Defects Found:**
  - Privacy Policy card in `SettingsScreen` opens `https://ramjidabhi.github.io/daily_gk/privacy.html` which currently returns HTTP 404.
  - Small interactive pills (`Listen/Stop` in `QuizScreen`, `Edit Time` in `SettingsScreen`) have slightly less than `48.dp` height on default density.
