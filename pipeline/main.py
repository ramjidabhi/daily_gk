"""Main entry point for the daily GK & Current Affairs pipeline."""

from __future__ import annotations

import argparse
from datetime import datetime, timezone
import hashlib
import json
from pathlib import Path
import random
import sys
import time

# Allow running both as `python pipeline/main.py` and as module import in pytest
SCRIPT_DIR = Path(__file__).resolve().parent
if str(SCRIPT_DIR) not in sys.path:
    sys.path.insert(0, str(SCRIPT_DIR))

from generator import (
    build_genai_client,
    generate_questions_batch,
    normalize_gujarati_digits,
    shuffle_question_options,
    verify_questions_blind,
)
from publish import IST, already_published_today, load_recent_question_texts, publish_day
from validator import validate_question


def load_config(config_path: Path) -> dict:
    return json.loads(config_path.read_text(encoding="utf-8"))


def make_question_id(run_date: str, source_key: str, question_text: str) -> str:
    digest = hashlib.sha1(f"{run_date}|{source_key}|{question_text}".encode("utf-8")).hexdigest()[:10]
    return f"{source_key}-{run_date}-{digest}"


def run_pipeline(
    config_path: Path,
    site_dir: Path,
    run_date: str | None = None,
) -> int:
    config = load_config(config_path)
    today_ist = run_date or datetime.now(IST).strftime("%Y-%m-%d")
    model = str(config["gemini_model"])
    batch_size = int(config.get("batch_size", 5))
    delay_seconds = float(config.get("request_delay_seconds", 4))
    retention_days = int(config.get("retention_days", 30))
    similarity_threshold = float(config.get("similarity_threshold", 0.75))
    min_quote_length = int(config.get("min_quote_length", 15))
    target_gk = int(config.get("target_gk", 20))
    target_ca = int(config.get("target_ca", 10))
    questions_per_article = int(config.get("questions_per_article", 4))

    print(f"[RUN] Date (IST): {today_ist} | Model: {model}")

    from sources.fetcher import fetch_all_enabled  # lazy import so --check-already-published needs stdlib only

    articles, source_errors = fetch_all_enabled(config)
    if source_errors:
        for err in source_errors:
            print(f"[WARN] {err}")

    if not articles:
        print("[FAIL] No articles could be fetched from any enabled source. Keeping old files.")
        return 1

    articles_by_url = {a.url: a for a in articles}
    client = build_genai_client()

    raw_candidates: list[dict] = []
    for start in range(0, len(articles), batch_size):
        batch = articles[start : start + batch_size]
        if start > 0 and delay_seconds > 0:
            time.sleep(delay_seconds)
        try:
            generated = generate_questions_batch(client, model, batch, questions_per_article=questions_per_article)
            print(f"[GEN] Batch {start // batch_size + 1}: produced {len(generated)} candidates")
            raw_candidates.extend(generated)
        except Exception as exc:
            print(f"[GEN ERROR] Batch {start // batch_size + 1} failed: {exc}")
            continue

    recent_texts = load_recent_question_texts(site_dir, max_days=retention_days)
    seen_texts = list(recent_texts)
    validated: list[dict] = []
    reject_counts: dict[str, int] = {}

    for cand in raw_candidates:
        ok, reason = validate_question(
            cand,
            articles_by_url=articles_by_url,
            seen_questions=seen_texts,
            min_quote_length=min_quote_length,
            similarity_threshold=similarity_threshold,
        )
        if not ok:
            reject_counts[reason] = reject_counts.get(reason, 0) + 1
            continue
        seen_texts.append(cand["question"])
        validated.append(cand)

    print(f"[VALIDATE] Accepted {len(validated)} / {len(raw_candidates)} | Rejects: {reject_counts}")
    if not validated:
        print("[FAIL] Zero valid quote-checked questions. Keeping old published files.")
        return 1

    verified = verify_questions_blind(
        client,
        model=model,
        questions=validated,
        batch_size=batch_size,
        delay_seconds=delay_seconds,
    )
    print(f"[VERIFY] Passed blind solver: {len(verified)} / {len(validated)}")
    if not verified:
        print("[FAIL] Zero questions passed blind second-call verification. Keeping old files.")
        return 1

    # Cap to target counts while keeping newest/verified items
    gk_list = [q for q in verified if q["subject"] == "GK"][:target_gk]
    ca_list = [q for q in verified if q["subject"] == "CURRENT_AFFAIRS"][:target_ca]
    final_items = gk_list + ca_list

    rng = random.Random(today_ist)
    formatted: list[dict] = []
    for item in final_items:
        art = articles_by_url[item["source_url"].strip()]
        normalized = {
            **item,
            "question": normalize_gujarati_digits(item["question"].strip()),
            "options": [normalize_gujarati_digits(o.strip()) for o in item["options"]],
            "explanation": normalize_gujarati_digits(item["explanation"].strip()),
            "question_en": str(item.get("question_en") or "").strip(),
            "options_en": [str(o).strip() for o in (item.get("options_en") or [])] if isinstance(item.get("options_en"), list) else [],
            "explanation_en": str(item.get("explanation_en") or "").strip(),
        }
        shuffled = shuffle_question_options(normalized, rng=rng)
        formatted.append(
            {
                "id": make_question_id(today_ist, art.source_key, shuffled["question"]),
                "subject": shuffled["subject"],
                "difficulty": shuffled.get("difficulty", "MEDIUM"),
                "question": shuffled["question"],
                "options": shuffled["options"],
                "question_en": shuffled.get("question_en", ""),
                "options_en": shuffled.get("options_en", []),
                "correct_index": int(shuffled["correct_index"]),
                "explanation": shuffled["explanation"],
                "explanation_en": shuffled.get("explanation_en", ""),
                # Use the article's REAL publication date so older news is never stamped as today!
                "question_date": art.published_date or today_ist,
                "source_name": art.source_name,
                "source_url": art.url,
                # Keep source_quote verbatim in its original language/digits
                "source_quote": item["source_quote"].strip(),
            }
        )

    index_payload = publish_day(
        site_dir=site_dir,
        run_date=today_ist,
        questions=formatted,
        retention_days=retention_days,
        now_utc=datetime.now(timezone.utc),
    )
    print(
        f"[PUBLISH] Published {len(formatted)} questions (GK={len(gk_list)}, CA={len(ca_list)}) "
        f"for {today_ist}. Retention days stored: {len(index_payload['dates'])}"
    )
    return 0


def main() -> int:
    parser = argparse.ArgumentParser(description="Daily Gujarati GK & Current Affairs generator")
    parser.add_argument("--config", default=str(SCRIPT_DIR / "config.json"))
    parser.add_argument("--site-dir", default=str(SCRIPT_DIR.parent / "site"))
    parser.add_argument("--check-already-published", action="store_true")
    args = parser.parse_args()

    today_ist = datetime.now(IST).strftime("%Y-%m-%d")
    if args.check_already_published:
        if already_published_today(Path(args.site_dir), today_ist):
            print("true")
        else:
            print("false")
        return 0

    return run_pipeline(Path(args.config), Path(args.site_dir), run_date=today_ist)


if __name__ == "__main__":
    raise SystemExit(main())
