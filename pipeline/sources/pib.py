"""Official PIB RSS & press release fetcher (uses www.pib.gov.in)."""

from __future__ import annotations

from datetime import datetime, timezone
from email.utils import parsedate_to_datetime
import xml.etree.ElementTree as ET

from bs4 import BeautifulSoup
import requests

from .base import SourceArticle, USER_AGENT, clean_text


def _normalize_pib_url(url: str) -> str:
    return url.replace("https://pib.gov.in/", "https://www.pib.gov.in/").replace(
        "http://pib.gov.in/", "https://www.pib.gov.in/"
    )


def _extract_pib_article_text(html: str) -> str:
    soup = BeautifulSoup(html, "html.parser")
    for tag in soup(["script", "style", "noscript", "header", "footer", "nav"]):
        tag.decompose()
    main = soup.find("div", id="PdfDiv") or soup.find("div", class_="innner-page-main-about-us-content-right-part") or soup.body
    raw = main.get_text(separator=" ") if main else soup.get_text(separator=" ")
    return clean_text(raw)


def _parse_pub_date(raw_date: str | None) -> str:
    if not raw_date:
        return datetime.now(timezone.utc).strftime("%Y-%m-%d")
    try:
        dt = parsedate_to_datetime(raw_date)
        return dt.strftime("%Y-%m-%d")
    except Exception:
        return datetime.now(timezone.utc).strftime("%Y-%m-%d")


def fetch_pib(config: dict, max_items: int = 12, timeout: int = 15) -> list[SourceArticle]:
    rss_url = config["rss_url"]
    source_name = config.get("name", "Press Information Bureau (PIB)")
    headers = {"User-Agent": USER_AGENT}

    resp = requests.get(rss_url, headers=headers, timeout=timeout)
    resp.raise_for_status()

    root = ET.fromstring(resp.content)
    items = root.findall(".//item")[:max_items]

    articles: list[SourceArticle] = []
    for item in items:
        title = clean_text(item.findtext("title") or "")
        link = _normalize_pib_url((item.findtext("link") or "").strip())
        if not link.startswith(("http://", "https://")):
            continue
        pub_date = _parse_pub_date(item.findtext("pubDate"))
        try:
            page = requests.get(link, headers=headers, timeout=timeout)
            page.raise_for_status()
            text = _extract_pib_article_text(page.text)
            if len(text) < 120:
                continue
            articles.append(
                SourceArticle(
                    source_key="pib",
                    source_name=source_name,
                    title=title or "PIB Press Release",
                    url=link,
                    published_date=pub_date,
                    text=text[:8000],
                )
            )
        except Exception as exc:
            print(f"[PIB] Skipping article {link}: {exc}")
            continue

    return articles
