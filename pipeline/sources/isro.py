"""Official ISRO press release fetcher with real date extraction."""

from __future__ import annotations

from datetime import datetime, timezone
import re
from urllib.parse import urljoin

from bs4 import BeautifulSoup
import requests

from .base import SourceArticle, USER_AGENT, clean_text

_SKIP_HREFS = {
    "index.html",
    "press.html",
    "aboutisro.html",
    "contactus.html",
    "copyright.html",
    "sitemap.html",
    "careers.html",
    "tenders.html",
}

_MONTHS = {
    "jan": 1, "january": 1,
    "feb": 2, "february": 2,
    "mar": 3, "march": 3,
    "apr": 4, "april": 4,
    "may": 5,
    "jun": 6, "june": 6,
    "jul": 7, "july": 7,
    "aug": 8, "august": 8,
    "sep": 9, "sept": 9, "september": 9,
    "oct": 10, "october": 10,
    "nov": 11, "november": 11,
    "dec": 12, "december": 12,
}


def extract_published_date(text: str, url: str = "", fallback: str | None = None) -> str:
    """
    Extract real publication date (YYYY-MM-DD) from ISRO article text or filename.
    Supports formats like:
    - "August 24, 2026"
    - "3 rd July, 2025" / "3rd July 2025"
    - "14-06-2025" / "14/06/2025"
    - URL suffix like "_14062025.html"
    """
    month_pat = "|".join(_MONTHS.keys())

    # Pattern 1: "August 24, 2026"
    m1 = re.search(rf"\b({month_pat})\s+(\d{{1,2}})(?:st|nd|rd|th)?,?\s+(20\d{{2}})\b", text, re.IGNORECASE)
    if m1:
        mon = _MONTHS[m1.group(1).lower()]
        day, year = int(m1.group(2)), int(m1.group(3))
        if 1 <= day <= 31:
            return f"{year:04d}-{mon:02d}-{day:02d}"

    # Pattern 2: "3 rd July, 2025" or "24 August 2026"
    m2 = re.search(rf"\b(\d{{1,2}})\s*(?:st|nd|rd|th)?\s+({month_pat}),?\s+(20\d{{2}})\b", text, re.IGNORECASE)
    if m2:
        day = int(m2.group(1))
        mon = _MONTHS[m2.group(2).lower()]
        year = int(m2.group(3))
        if 1 <= day <= 31:
            return f"{year:04d}-{mon:02d}-{day:02d}"

    # Pattern 3: DD-MM-YYYY or DD/MM/YYYY
    m3 = re.search(r"\b(\d{1,2})[-/](\d{1,2})[-/](20\d{2})\b", text)
    if m3:
        day, mon, year = int(m3.group(1)), int(m3.group(2)), int(m3.group(3))
        if 1 <= mon <= 12 and 1 <= day <= 31:
            return f"{year:04d}-{mon:02d}-{day:02d}"

    # Pattern 4: URL ending in _DDMMYYYY.html
    m4 = re.search(r"_(\d{2})(\d{2})(20\d{2})\.html", url, re.IGNORECASE)
    if m4:
        day, mon, year = int(m4.group(1)), int(m4.group(2)), int(m4.group(3))
        if 1 <= mon <= 12 and 1 <= day <= 31:
            return f"{year:04d}-{mon:02d}-{day:02d}"

    return fallback or datetime.now(timezone.utc).strftime("%Y-%m-%d")


def _extract_isro_article_text(html: str) -> str:
    soup = BeautifulSoup(html, "html.parser")
    for tag in soup(["script", "style", "noscript", "header", "footer", "nav"]):
        tag.decompose()
    main = soup.find("main") or soup.find("article") or soup.find("div", class_="content") or soup.body
    raw = main.get_text(separator=" ") if main else soup.get_text(separator=" ")
    return clean_text(raw)


def fetch_isro(config: dict, max_items: int = 12, timeout: int = 15) -> list[SourceArticle]:
    press_url = config["press_url"]
    source_name = config.get("name", "ISRO / DOS")
    headers = {"User-Agent": USER_AGENT}
    today_str = datetime.now(timezone.utc).strftime("%Y-%m-%d")

    resp = requests.get(press_url, headers=headers, timeout=timeout)
    resp.raise_for_status()

    soup = BeautifulSoup(resp.text, "html.parser")
    seen_urls: set[str] = set()
    candidates: list[tuple[str, str]] = []

    for a in soup.find_all("a", href=True):
        href = a["href"].strip()
        if not href.lower().endswith(".html"):
            continue
        if href.lower() in _SKIP_HREFS:
            continue
        text = clean_text(a.get_text())
        if len(text) < 12:
            continue
        full_url = urljoin(press_url, href)
        if "isro.gov.in" not in full_url or full_url in seen_urls:
            continue
        seen_urls.add(full_url)
        candidates.append((text, full_url))
        if len(candidates) >= max_items:
            break

    articles: list[SourceArticle] = []
    for title, url in candidates:
        try:
            page = requests.get(url, headers=headers, timeout=timeout)
            page.raise_for_status()
            text = _extract_isro_article_text(page.text)
            if len(text) < 120:
                continue
            pub_date = extract_published_date(text[:600], url=url, fallback=today_str)
            articles.append(
                SourceArticle(
                    source_key="isro",
                    source_name=source_name,
                    title=title,
                    url=url,
                    published_date=pub_date,
                    text=text[:8000],
                )
            )
        except Exception as exc:
            print(f"[ISRO] Skipping article {url}: {exc}")
            continue

    return articles
