"""Official Technology Development Board (TDB / DST, Government of India) fetcher."""

from __future__ import annotations

from datetime import datetime, timezone
from urllib.parse import urljoin

from bs4 import BeautifulSoup
import requests

from .base import SourceArticle, USER_AGENT, clean_text
from .isro import extract_published_date

_SKIP_PREFIXES = (
    "/sites/",
    "/about",
    "/contact",
    "/copyright",
    "/privacy",
    "/terms",
    "/press-release",
    "/final-compendium",
    "/hindi",
    "/hi/",
    "/en/",
)


def _extract_tdb_article_text(html: str) -> str:
    soup = BeautifulSoup(html, "html.parser")
    for tag in soup(["script", "style", "noscript", "header", "footer", "nav"]):
        tag.decompose()
    main = soup.find("article") or soup.find("main") or soup.find("div", class_="field--name-body") or soup.body
    raw = main.get_text(separator=" ") if main else soup.get_text(separator=" ")
    return clean_text(raw)


def fetch_tdb(config: dict, max_items: int = 15, timeout: int = 15) -> list[SourceArticle]:
    press_url = config["press_url"]
    source_name = config.get("name", "TDB / DST (Govt of India)")
    headers = {"User-Agent": USER_AGENT}
    today_str = datetime.now(timezone.utc).strftime("%Y-%m-%d")

    resp = requests.get(press_url, headers=headers, timeout=timeout)
    resp.raise_for_status()

    soup = BeautifulSoup(resp.text, "html.parser")
    seen_urls: set[str] = set()
    candidates: list[tuple[str, str]] = []

    for a in soup.find_all("a", href=True):
        href = a["href"].strip()
        if not href.startswith("/tdb"):
            continue
        if any(href.lower().startswith(p) for p in _SKIP_PREFIXES):
            continue
        if href.lower().endswith((".pdf", ".jpg", ".png", ".zip")):
            continue
        title = clean_text(a.get_text())
        if len(title) < 20:
            continue
        full_url = urljoin(press_url, href)
        if full_url in seen_urls:
            continue
        seen_urls.add(full_url)
        candidates.append((title, full_url))
        if len(candidates) >= max_items:
            break

    articles: list[SourceArticle] = []
    for title, url in candidates:
        try:
            page = requests.get(url, headers=headers, timeout=timeout)
            page.raise_for_status()
            text = _extract_tdb_article_text(page.text)
            if len(text) < 120:
                continue
            pub_date = extract_published_date(text[:700], url=url, fallback=today_str)
            articles.append(
                SourceArticle(
                    source_key="tdb",
                    source_name=source_name,
                    title=title,
                    url=url,
                    published_date=pub_date,
                    text=text[:8000],
                )
            )
        except Exception as exc:
            print(f"[TDB] Skipping article {url}: {exc}")
            continue

    return articles
