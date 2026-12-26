# Market Research — Gujarat & Indian Competitive Exam Apps

## 1. Key Findings & Sources

### A. Gujarat Competitive Exam Landscape (WebSankul, GyanLive, World Inbox)
- **What we discovered:** Top Gujarat exam apps on Google Play—**WebSankul**, **GyanLive**, and **World Inbox**—focus on GPSC Class 1–2, GSSSB/CCE, Talati, Junior Clerk, PSI, and Constable exams. They provide Gujarat-specific GK, mock tests, and daily quizzes, but primarily monetize through paid video batches, e-books, and physical book sales, often requiring phone/OTP registration.
- **Why it matters:** Many rural and budget-conscious aspirants in Gujarat only want reliable daily MCQ practice, Maths/Reasoning drills, and verified Current Affairs without mandatory login, ads, or expensive coaching bundles.
- **Source URLs:**
  - WebSankul: https://websankul.com/
  - GyanLive: https://gyanlive.org/
- **How it improves our app:** Lean into our unique differentiators—**100% free, zero ads, zero login, full offline Maths/GK**, and **verified official sources (ISRO/TDB) with exact quotes**.

### B. National Exam Platforms & User Complaints (Testbook, Adda247)
- **What we discovered:**
  1. **Testbook** is praised for its real exam-like mock test interface (answered/skipped/marked palette), but users complain about inconsistent Dark Mode contrast bugs, mid-test sync freezes on unstable mobile data, and notification spam.
  2. **Adda247** is praised for vernacular language support and Night Mode reading, but users complain about cluttered home screens filled with promo banners, pop-ups, and offline content disappearing or failing to load.
- **Why it matters:** Gujarat students frequently study on mid-range/low-RAM Android phones over fluctuating 4G/5G in semi-urban and rural areas.
- **Source URLs:**
  - Testbook UX & Dark Mode analysis: https://medium.com/ (search grounding ref `[3]`)
  - Testbook user feedback: https://www.trustpilot.com/
  - Adda247 vernacular & night mode: https://www.adda247.com/ and https://www.bankersadda.com/
  - Adda247 user complaints: https://www.apptally.net/
- **How it improves our app:**
  - Keep our Home screen **clutter-free** (no banners/pop-ups).
  - Fix every **Dark Mode contrast defect** (remove hardcoded light pastel hexes in dark mode).
  - Ensure **100% offline resilience** with clear empty/error states instead of silent failures.

### C. Google Play Quality & Accessibility Standards (Material 3 & 48dp Rule)
- **What we discovered:** Google Play App Quality Guidelines require interactive touch targets to be at least **48 × 48 dp**, text contrast ratios of at least **4.5:1** (normal text) and **3:1** (large text/UI components), meaningful `contentDescription` labels for TalkBack, and edge-to-edge system bar legibility.
- **Why it matters:** Meets Play Store quality review expectations and makes the app comfortable for Large Text users and one-handed study.
- **Source URLs:**
  - Android Accessibility & App Quality: https://developer.android.com/docs/quality-guidelines/core-app-quality
  - Material Accessibility & 48dp targets: https://developer.android.com/guide/topics/ui/accessibility/apps
- **How it improves our app:** Audit all small pills/chips/icon buttons for 48dp touch targets, fix hardcoded light-mode colors in Dark Mode, and ensure every icon/image has proper accessibility semantics.
