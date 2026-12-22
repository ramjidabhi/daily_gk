# Google Play Data Safety Checklist

Matches **Stage 4** of ગુજરાત પરીક્ષા ક્વિઝ (`com.gujaratexam.quiz`).
Re-check every answer if you later add ads, analytics, login, or crash reporting.

## Summary Answers for Play Console
- **Does your app collect or share any of the required user data types?** → **No**
- **Is all of the user data collected by your app encrypted in transit?** → **Not applicable** (no user data collected). *Note: public quiz JSON is fetched over `https://` only.*
- **Do you provide a way for users to request that their data be deleted?** → **Not applicable** (no account/server-side user data; users can clear app storage or uninstall anytime).

## Item-by-Item Check
| Play Console Question | Answer | Why (Matches Our App) |
|---|---|---|
| Account creation / login | **No** | Zero login or registration |
| Ads / Advertising ID | **No** | Zero ad SDKs |
| Analytics / crash SDK | **No** | Zero Firebase / analytics / crashlytics SDKs |
| Location | **No** | No location permission |
| Contacts / Phone / SMS | **No** | No such permissions |
| Camera / Microphone / Photos | **No** | No media permissions |
| User quiz history & bookmarks | **Stored locally on device only** | Saved in Room database (`quiz_app.db`), optionally backed up to user's own Google Drive via Android Auto Backup |
| Daily reminder settings | **Stored locally on device only** | Saved in DataStore (`user_prefs.preferences_pb`) |
| Network permission (`INTERNET`) | **Read-only public JSON fetch** | Downloads static GitHub Pages JSON (`https://...`); uploads no personal data |
| Notification permission (`POST_NOTIFICATIONS`) | **Local study reminders only** | WorkManager local notification at user-chosen time |
| "Report question" button | **User-initiated email intent** | Opens user's own email app (`mailto:`); developer receives an email only if the user presses Send |
| Third-party data sharing | **No** | No third-party SDKs or servers receive user data |

## Important Extra Play Console Declarations
- **App Content → Ads:** Select **"No, my app does not contain ads."**
- **App Content → Government apps:** Select **"No"** (this is NOT a government app). Keep the clear non-affiliation notice in both the app AND your Play Store description, and link to official sources (`https://www.pib.gov.in/` and `https://www.isro.gov.in/`).
- **App Content → Privacy Policy:** Host [PRIVACY_POLICY.md](PRIVACY_POLICY.md) on a public `https://` URL (for example, on GitHub Pages) and paste that exact URL into Play Console. Replace `YOUR_SUPPORT_EMAIL@example.com` first!
- **App Content → Target audience:** Choose the appropriate age group (e.g., 13+ / 18+ exam aspirants). If you select under 13, Google Play Families policies apply.
