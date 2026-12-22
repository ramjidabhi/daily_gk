"""Publishes daily JSON files to GitHub Pages folder with 30-day retention."""

from __future__ import annotations

from datetime import datetime, timedelta, timezone
import json
import os
from pathlib import Path
import tempfile

IST = timezone(timedelta(hours=5, minutes=30))


def atomic_write_json(path: Path, data: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    fd, tmp_name = tempfile.mkstemp(prefix=".tmp_", suffix=".json", dir=str(path.parent))
    try:
        with os.fdopen(fd, "w", encoding="utf-8") as handle:
            json.dump(data, handle, ensure_ascii=False, indent=2)
            handle.write("\n")
        os.replace(tmp_name, path)
    except Exception:
        if os.path.exists(tmp_name):
            os.unlink(tmp_name)
        raise


def load_recent_question_texts(site_dir: Path, max_days: int = 30) -> list[str]:
    """Load question texts from previously published days for cross-day duplicate filtering."""
    days_dir = site_dir / "days"
    if not days_dir.exists():
        return []
    files = sorted(days_dir.glob("*.json"), reverse=True)[:max_days]
    texts: list[str] = []
    for f in files:
        try:
            payload = json.loads(f.read_text(encoding="utf-8"))
            for q in payload.get("questions", []):
                txt = str(q.get("question") or "").strip()
                if txt:
                    texts.append(txt)
        except Exception:
            continue
    return texts


def publish_day(
    site_dir: Path,
    run_date: str,
    questions: list[dict],
    retention_days: int = 30,
    now_utc: datetime | None = None,
) -> dict:
    """
    Atomically writes:
    - site/days/YYYY-MM-DD.json
    - site/latest.json
    - site/index.json (newest dates first, capped at `retention_days`)
    Prunes day files older than `retention_days`.
    """
    if not questions:
        raise ValueError("Refusing to publish empty question list; keeping previous files intact.")

    now = now_utc or datetime.now(timezone.utc)
    timestamp_utc = now.strftime("%Y-%m-%dT%H:%M:%SZ")
    timestamp_ist = now.astimezone(IST).strftime("%Y-%m-%d %H:%M IST")

    day_payload = {
        "date": run_date,
        "last_updated_utc": timestamp_utc,
        "last_updated_ist": timestamp_ist,
        "count": len(questions),
        "questions": questions,
    }

    days_dir = site_dir / "days"
    day_file = days_dir / f"{run_date}.json"
    atomic_write_json(day_file, day_payload)
    atomic_write_json(site_dir / "latest.json", day_payload)

    # Prune old files keeping at most `retention_days` newest valid YYYY-MM-DD.json files
    all_day_files = sorted(days_dir.glob("*.json"), key=lambda p: p.stem, reverse=True)
    kept_files = all_day_files[:retention_days]
    for old_file in all_day_files[retention_days:]:
        old_file.unlink(missing_ok=True)

    index_payload = {
        "last_updated_utc": timestamp_utc,
        "last_updated_ist": timestamp_ist,
        "latest_date": kept_files[0].stem if kept_files else run_date,
        "dates": [p.stem for p in kept_files],
    }
    atomic_write_json(site_dir / "index.json", index_payload)
    return index_payload


def already_published_today(site_dir: Path, today_ist: str) -> bool:
    """Used by the 7:47 AM IST retry job to skip cleanly if 6:17 AM already succeeded."""
    index_file = site_dir / "index.json"
    if not index_file.exists():
        return False
    try:
        payload = json.loads(index_file.read_text(encoding="utf-8"))
        return today_ist in payload.get("dates", [])
    except Exception:
        return False
