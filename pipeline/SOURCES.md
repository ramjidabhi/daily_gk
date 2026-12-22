# Source Verification Report

Checked on: **2026-12-22** (from local computer; confirm again on first live GitHub Actions run).

## Enabled Sources

### 1. Press Information Bureau (PIB) — `www.pib.gov.in`
- **Official?** Yes — Government of India's official press release agency.
- **Reuse allowed?** Yes — PIB's Copyright Policy allows free reproduction without prior permission, provided material is reproduced accurately, not used in a derogatory or misleading context, and the source (**Press Information Bureau / Government of India**) is prominently acknowledged. Third-party copyrighted items are excluded.
- **Reachable?**
  - Bare `https://pib.gov.in/RssMain.aspx?...` returned **HTTP 403 Forbidden**.
  - `https://www.pib.gov.in/RssMain.aspx?ModId=6&Lang=1&Regid=3` returned **HTTP 200 OK** with 20 live RSS items.
  - Individual release page (`https://www.pib.gov.in/PressReleaseIframePage.aspx?PRID=...`) returned **HTTP 200 OK**.
  - **Note:** Confirm reachability from **GitHub Actions cloud runners** during your first live workflow run.
- **Pipeline status:** Enabled (`"enabled": true` in `config.json`).

### 2. ISRO / Department of Space — `www.isro.gov.in`
- **Official?** Yes — Official portal of the Indian Space Research Organisation.
- **Reuse allowed?** Yes — ISRO/DOS Copyright Policy allows free reproduction in any format without prior permission, provided material is accurate, not derogatory/misleading, and the source (**ISRO / DOS**) is prominently acknowledged. Third-party items are excluded.
- **Reachable?**
  - `https://www.isro.gov.in/Press.html` returned **HTTP 200 OK**.
  - Sample press release article (`3rd_National_Space_Day_2026.html`) returned **HTTP 200 OK**.
  - **Note:** Confirm reachability from **GitHub Actions cloud runners** during your first live workflow run.
- **Pipeline status:** Enabled (`"enabled": true` in `config.json`).

## Excluded / Disabled Sources

- **All India Radio (AIR):** Explicitly **NOT used** and not implemented.
- **Reserve Bank of India (RBI):** Switched **OFF** (`"enabled": false`) until you confirm permission.
- **Gujarat Information Department:** Switched **OFF** (`"enabled": false`) until you confirm permission.

## Important Safety Note
- Every generated question MUST contain a `source_url` and an exact `source_quote` verified by Python code inside the downloaded source text.
- A second blind Gemini call solves each question without seeing the answer; mismatches are rejected.
- If a source fails, the pipeline logs the error and continues with the other enabled sources.
- If the whole run fails, previously published JSON files on GitHub Pages are kept unchanged, and GitHub Actions notifies you by email.
