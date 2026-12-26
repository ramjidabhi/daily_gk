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

### 3. Technology Development Board (TDB / DST) — `tdb.gov.in`
- **Official?** Yes — statutory body under the Department of Science and Technology (DST), Government of India.
- **Reuse allowed?** Yes — copyright policy permits free reproduction in any format **without requiring specific permission**, provided material is accurate, not derogatory/misleading, and the source (**Technology Development Board / Department of Science & Technology, Government of India**) is prominently acknowledged. Third-party items are excluded.
- **Reachable?** `https://tdb.gov.in/press-release/` returned **HTTP 200 OK** with clean static press release links and full article text (200 OK).
- **Note:** Confirm reachability from **GitHub Actions cloud runners** during your next live workflow run.
- **Pipeline status:** Enabled (`"enabled": true` in `config.json`). Provides strong science/tech/innovation redundancy whenever `www.pib.gov.in` returns 403 on GitHub cloud IPs.

## Rejected Candidates (Checked & Excluded)
- **Ministry of External Affairs (`mea.gov.in`):** Policy says contents may NOT be reproduced without prior permission → excluded.
- **NITI Aayog (`niti.gov.in`):** Requires prior email permission & returned 403 → excluded.
- **CSIR (`csir.res.in`), DBT (`dbt.gov.in`), NCERT (`ncert.nic.in`):** Require prior permission → excluded.
- **DST main site (`dst.gov.in`):** Allows reuse, but pages are JS-rendered (0 static links) → excluded in favor of TDB/DST static HTML.
- **MyGov Blog (`blog.mygov.in`):** Contains third-party/user-submitted items → excluded for safety.

## Excluded / Disabled Sources

- **All India Radio (AIR):** Explicitly **NOT used** and not implemented.
- **Reserve Bank of India (RBI):** Switched **OFF** (`"enabled": false`) until you confirm permission.
- **Gujarat Information Department:** Switched **OFF** (`"enabled": false`) until you confirm permission.

## Important Safety Note
- Every generated question MUST contain a `source_url` and an exact `source_quote` verified by Python code inside the downloaded source text.
- A second blind Gemini call solves each question without seeing the answer; mismatches are rejected.
- If a source fails, the pipeline logs the error and continues with the other enabled sources.
- If the whole run fails, previously published JSON files on GitHub Pages are kept unchanged, and GitHub Actions notifies you by email.
