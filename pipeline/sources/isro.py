"""Official ISRO press release fetcher."""

from __future__ import annotations

from datetime import datetime, timezone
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
}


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
            articles.append(
                SourceArticle(
                    source_key="isro",
                    source_name=source_name,
                    title=title,
                    url=url,
                    published_date=today_str,
                    text=text[:8000],
                )
            )
        except Exception as exc:
            print(f"[ISRO] Skipping article {url}: {exc}")
            continue

    return articles
