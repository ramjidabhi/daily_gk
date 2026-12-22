# App Specification

## APP
- A Gujarati quiz app for Gujarat government exam students.
- Kotlin, Jetpack Compose, minimum SDK 26, target SDK 36.
- All text shown to students is in Gujarati. No login. No ads.

## WORKING RULES
- First save this whole specification as SPEC.md.
- Then show the plan and folder structure. Wait for my "yes".
- Build one stage at a time. Wait for my "yes" before the next.
- After each stage, run the tests and tell me: what passed, what failed, what is NOT tested, and what I must check on my phone.
- Never say something works if you did not run it.
- Use simple, common libraries. Ask before adding a paid service.

## STAGE 1: APP
- 100 questions daily: 70 maths/reasoning, 20 GK, 10 current affairs, in 4 sets of 25.
- 4 options, 1 correct answer, short explanation, score.
- Save every question and answer in a Room database.
- Daily streak (one finished set keeps it).
- Reminder notification at a time the student chooses.
- Works offline. Use sample questions in this stage.
- Revision: wrong questions, bookmarks, by date, by subject, Quick 10/25/50.
- Repeat a wrong question after 1 day, then 7, then 30. If wrong again, restart at 1 day.
- Dark mode, large text, Android auto backup.

## STAGE 2: MATHS AND REASONING
- Generated on the phone, 40+ types, easy/medium/hard.
- The date is the random seed. Answers are calculated by code.
- No duplicate options.
- Unit tests covering 1,000 days.

## STAGE 3: GK AND CURRENT AFFAIRS
- GitHub Actions job in Python, 6:17 AM India time, retry at 7:47 AM only if the first run failed or did not run.
- Sources: PIB and ISRO. Before using any source, check that it is official, allows reuse, and can be reached from GitHub.
- Do not use All India Radio. Keep RBI and Gujarat Information Department switched off until I confirm permission.
- If one source fails, continue with the others.
- Gemini API free tier Flash model. Model name in config. Send questions in batches to stay within free limits.
- Every GK and current affairs question needs a source link and an exact quote. Code must check that the quote exists in the downloaded source text.
- A second AI call solves each question without seeing the answer. Reject it if the answers differ.
- Reject duplicates. No source, no question.
- Publish JSON on GitHub Pages, keeping the last 30 days.
- If the run fails, keep the old file and notify me by email.
- If there are fewer than 10 new current affairs, the app fills the gap with recent ones and shows their dates.
- The app shows newest first and "Last updated".

## STAGE 4: SAFETY AND RELEASE
- API key only in GitHub Secrets, never in app, files or logs.
- "Report question" button that opens email.
- Show "AI generated, may contain errors" and "Not a government app", with source links.
- Privacy policy and Data safety checklist that match the app.
- Guide me step by step to make a signed app bundle and publish on Play, including the closed testing requirement.
