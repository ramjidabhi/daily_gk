"""Runs all enabled sources independently so one failure never stops the others."""

from __future__ import annotations

from .base import SourceArticle
from .isro import fetch_isro
from .pib import fetch_pib
from .tdb import fetch_tdb

FETCHERS = {
    "pib": fetch_pib,
    "isro": fetch_isro,
    "tdb": fetch_tdb,
}


def fetch_all_enabled(config: dict) -> tuple[list[SourceArticle], list[str]]:
    """
    Returns (articles, errors).
    Disabled sources (such as RBI and Gujarat Info until approved) are strictly skipped.
    All India Radio is never implemented or allowed.
    If one source fails (e.g. PIB returns 403 on GitHub runners), others still run cleanly.
    """
    sources_cfg = config.get("sources", {})
    max_items = int(config.get("max_articles_per_source", 15))

    all_articles: list[SourceArticle] = []
    errors: list[str] = []

    for key, src_cfg in sources_cfg.items():
        if key == "air" or "all india radio" in src_cfg.get("name", "").lower():
            errors.append(f"Blocked forbidden source: {key}")
            continue
        if not src_cfg.get("enabled", False):
            print(f"[SOURCE] Skipped disabled source: {key}")
            continue
        fetcher = FETCHERS.get(key)
        if fetcher is None:
            print(f"[SOURCE] No fetcher registered for: {key}")
            continue
        try:
            fetched = fetcher(src_cfg, max_items=max_items)
            print(f"[SOURCE] {key}: fetched {len(fetched)} articles")
            all_articles.extend(fetched)
        except Exception as exc:
            msg = f"{key} failed: {exc}"
            print(f"[SOURCE ERROR] {msg}")
            errors.append(msg)

    return all_articles, errors
