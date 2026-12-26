# Remaining Issues & Known Limitations

1. **Live Daily CA Volume (External Constraint):** With `pib.gov.in` disabled (HTTP 403 on GitHub cloud IPs) and `rbi`/`gujarat_info` kept disabled pending permission, `isro` and `tdb` alone may yield fewer than 10 brand-new Current Affairs items per day; the app fills any gap from recent cached days and offline samples with dates shown.
2. **Manual UI / TalkBack & Closed Testing:** Automated `androidTest` Compose UI tests and a full TalkBack screen-reader pass were not executed; these should be verified manually during the Google Play 12-tester / 14-day closed testing phase.
3. **Push Required for Hosted `privacy.html` & Bilingual Feed:** `site/privacy.html`, `docs/privacy.html`, and the updated `pipeline/` files must be pushed to `main` on GitHub for `privacy.html` and tomorrow's 6:17 AM IST bilingual JSON run to go live.
