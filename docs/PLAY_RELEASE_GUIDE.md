# Step-by-Step Guide: Signed App Bundle (`.aab`) & Google Play Release

Written in simple English for a solo developer.

---

## Step 1: Update Two Placeholders First
Before building your release bundle:
1. Open [FeedConfig.kt](../app/src/main/java/com/gujaratexam/quiz/data/sync/FeedConfig.kt) and set `BASE_URL` to your real GitHub Pages URL (example: `"https://yourusername.github.io/your-repo/"`).
2. Open [ReportConfig.kt](../app/src/main/java/com/gujaratexam/quiz/data/ReportConfig.kt) and replace `support@example.com` with your real support email.
3. Update `YOUR_SUPPORT_EMAIL@example.com` in [PRIVACY_POLICY.md](PRIVACY_POLICY.md) and host it on a public `https://` page (for example, GitHub Pages).

---

## Step 2: Create Your Release Keystore (One Time Only!)
Your keystore signs your app so Google Play knows updates come from you.
**Keep a safe backup copy offline (not in Git!).** If you lose it, updating can become painful (though Play App Signing helps).

On Windows PowerShell (in `D:\gk`):
```powershell
& "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot\bin\keytool.exe" `
  -genkey -v `
  -keystore gujarat-quiz-release.jks `
  -keyalg RSA -keysize 2048 -validity 10000 `
  -alias gujarat-quiz
```
It will ask you for:
- A strong keystore password
- Your name / city / state / country (`IN`)
- A key password (you can use the same password or a separate one)

---

## Step 3: Create `keystore.properties` (Already Git-Ignored!)
Create `D:\gk\keystore.properties` (never commit it — `.gitignore` already blocks it):
```properties
storeFile=gujarat-quiz-release.jks
storePassword=YOUR_KEYSTORE_PASSWORD
keyAlias=gujarat-quiz
keyPassword=YOUR_KEY_PASSWORD
```

`app/build.gradle.kts` is already set up to read `keystore.properties` automatically for release builds.

---

## Step 4: Build the Signed Android App Bundle (`.aab`)
Run from Windows Command Prompt / PowerShell inside `D:\gk`:
```powershell
gradle :app:bundleRelease --no-daemon
```
*(Or in Android Studio: **Build → Generate Signed App Bundle / APK → Android App Bundle**, choose `gujarat-quiz-release.jks`.)*

Your signed file will be created at:
```text
D:\gk\app\build\outputs\bundle\release\app-release.aab
```

Every time you upload a new version to Play later, increase `versionCode` by 1 (and update `versionName`) in `app/build.gradle.kts`.

---

## Step 5: Set Up GitHub Secrets & Pages (Stage 3 Live Sync)
1. Push your project to a GitHub repository.
2. Confirm `git status` does **NOT** show `gujarat-quiz-release.jks`, `keystore.properties`, or `local.properties`.
3. In GitHub → **Settings → Secrets and variables → Actions → New repository secret**:
   - Name: `GEMINI_API_KEY`
   - Value: your Gemini API key (from Google AI Studio)
4. Enable **GitHub Pages** serving the `site/` folder (using branch or a Pages deploy workflow).
5. Run **Actions → Daily GK & Current Affairs → Run workflow** once manually to verify:
   - GitHub servers can reach `www.pib.gov.in` and `www.isro.gov.in`.
   - Gemini free-tier model (`gemini-3.5-flash-lite`) generates and verifies questions.
   - `site/index.json` and `site/latest.json` appear and open in your browser.
6. Confirm GitHub Actions failure email notifications are enabled under your GitHub account notification settings.

---

## Step 6: Create the App in Google Play Console
1. Sign up at Google Play Console (one-time \$25 developer fee — ask before paying if you haven't already created your account).
2. Click **Create app**:
   - Language: Gujarati (or English default + Gujarati translation)
   - App name: e.g., **ગુજરાત પરીક્ષા ક્વિઝ**
   - Type: **App** · **Free**
3. Fill in **App content** forms:
   - **Privacy Policy URL** (hosted `PRIVACY_POLICY.md`)
   - **Data Safety** (follow [DATA_SAFETY_CHECKLIST.md](DATA_SAFETY_CHECKLIST.md))
   - **Ads:** No ads
   - **Government apps:** **No** (clearly state in the store listing: *"This is NOT an official government app. It is not affiliated with or endorsed by the Government of India or Government of Gujarat."* and list source URLs: `https://www.pib.gov.in/` and `https://www.isro.gov.in/`)
   - **Content rating** & **Target audience**
4. Prepare Store Listing assets:
   - App icon (`512 × 512` PNG)
   - Feature graphic (`1024 × 500` PNG)
   - At least 2 phone screenshots (take them on your phone!)
   - Short & full description (include the non-government & AI-generated notices)

---

## Step 7: Closed Testing Requirement (Mandatory for Personal Accounts)
For **personal Google Play developer accounts created after November 13, 2023**, Google requires a closed test before Production is unlocked:
1. Go to **Testing → Closed testing → Manage track → Create new release**.
2. Upload your signed `app-release.aab` and roll it out to the Closed testing track.
3. Add an email list (or Google Group) of **at least 12 real testers** *(tip: invite 15–20 friends/students so if 1 or 2 opt out, you never drop below 12!)*.
4. Share the opt-in link with them. Each tester must:
   - Click the opt-in link and accept
   - Install the app from Google Play
   - Keep it installed and stay opted in for **at least 14 consecutive days**
5. Collect real feedback (ask them to test Gujarati text, dark mode, large text, quiz answers, bookmarking, and daily reminders).
6. After **14 continuous days** with **12+ opted-in testers**, go to the Play Console **Dashboard** and click **Apply for production**.
7. Answer Google's questions honestly about your testing and feedback. Once approved, you can publish to **Production**!

---

## Final Pre-Launch Checklist
- [ ] Real GitHub Pages URL added in `FeedConfig.kt`
- [ ] Real support email added in `ReportConfig.kt` and `PRIVACY_POLICY.md`
- [ ] Keystore backed up safely offline (NOT in Git)
- [ ] `GEMINI_API_KEY` only in GitHub Secrets (never in repo/logs/app)
- [ ] Tested release `.aab` via Play Internal Testing or Closed Testing on your phone
- [ ] Non-government disclaimer and official source links visible in both the app AND Play Store listing
