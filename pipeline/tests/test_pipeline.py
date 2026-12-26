"""Offline pytest suite for Stage 3 GK & Current Affairs pipeline."""

from __future__ import annotations

from datetime import datetime, timezone
import json
from pathlib import Path
import sys

import pytest

PIPELINE_DIR = Path(__file__).resolve().parent.parent
if str(PIPELINE_DIR) not in sys.path:
    sys.path.insert(0, str(PIPELINE_DIR))

from generator import verify_questions_blind
from publish import already_published_today, publish_day
from sources.base import SourceArticle
from sources.fetcher import fetch_all_enabled
from validator import (
    is_duplicate_question,
    quote_exists_in_source,
    validate_question,
)


def _sample_article(url: str = "https://www.isro.gov.in/sample.html") -> SourceArticle:
    return SourceArticle(
        source_key="isro",
        source_name="ISRO / DOS",
        title="Sample Launch",
        url=url,
        published_date="2026-12-22",
        text=(
            "ISRO successfully launched the navigation satellite from Sriharikota "
            "at 06:00 IST using the PSLV rocket."
        ),
    )


def _valid_candidate(url: str = "https://www.isro.gov.in/sample.html") -> dict:
    return {
        "subject": "CURRENT_AFFAIRS",
        "difficulty": "EASY",
        "question": "ISRO એ નેવિગેશન ઉપગ્રહ કયા સ્થળેથી લોન્ચ કર્યો?",
        "options": ["શ્રીહરિકોટા", "થુમ્બા", "બેંગલુરુ", "અમદાવાદ"],
        "correct_index": 0,
        "explanation": "ISRO એ શ્રીહરિકોટાથી આ ઉપગ્રહ લોન્ચ કર્યો હતો.",
        "source_url": url,
        "source_quote": "launched the navigation satellite from Sriharikota",
    }


def test_quote_check_matches_exact_and_whitespace_variants():
    src = "ISRO   launched the\nnavigation satellite from   Sriharikota."
    assert quote_exists_in_source("launched the navigation satellite from Sriharikota", src)
    assert not quote_exists_in_source("launched from Ahmedabad", src)
    assert not quote_exists_in_source("short", src)


def test_validate_rejects_missing_source_and_fabricated_quote():
    art = _sample_article()
    by_url = {art.url: art}

    no_url = _valid_candidate()
    no_url["source_url"] = ""
    ok, reason = validate_question(no_url, by_url, [])
    assert not ok and reason == "missing_or_invalid_source_url"

    bad_url = _valid_candidate()
    bad_url["source_url"] = "https://example.com/fake"
    ok, reason = validate_question(bad_url, by_url, [])
    assert not ok and reason == "source_url_not_in_downloaded_articles"

    fake_quote = _valid_candidate()
    fake_quote["source_quote"] = "ISRO launched from Ahmedabad today"
    ok, reason = validate_question(fake_quote, by_url, [])
    assert not ok and reason == "quote_not_found_in_source_text"


def test_validate_rejects_duplicate_options_and_duplicate_questions():
    art = _sample_article()
    by_url = {art.url: art}

    dup_opts = _valid_candidate()
    dup_opts["options"] = ["શ્રીહરિકોટા", "શ્રીહરિકોટા", "બેંગલુરુ", "અમદાવાદ"]
    ok, reason = validate_question(dup_opts, by_url, [])
    assert not ok and reason == "duplicate_options"

    valid = _valid_candidate()
    ok, reason = validate_question(valid, by_url, [])
    assert ok and reason == "ok"

    ok, reason = validate_question(valid, by_url, [valid["question"]])
    assert not ok and reason == "duplicate_question"

    assert is_duplicate_question(
        "ISRO એ નેવિગેશન ઉપગ્રહ કયા સ્થળેથી લોન્ચ કર્યો?",
        ["ISRO એ નેવિગેશન ઉપગ્રહ કયા સ્થળેથી લોન્ચ કર્યો"],
    )


def test_blind_solver_rejects_disagreement_and_hides_answer():
    q1 = _valid_candidate()
    q2 = _valid_candidate()
    q2["question"] = "બીજો પ્રશ્ન કયો છે?"
    q2["correct_index"] = 2

    captured_prompts: list[str] = []

    class FakeInteractions:
        def create(self, model, input, response_format, store):
            captured_prompts.append(input)

            class Resp:
                output_text = json.dumps(
                    {
                        "answers": [
                            {"id": 0, "selected_index": 0},  # agrees with q1
                            {"id": 1, "selected_index": 1},  # disagrees with q2 (gen=2)
                        ]
                    }
                )

            return Resp()

    class FakeClient:
        interactions = FakeInteractions()

    kept = verify_questions_blind(FakeClient(), "gemini-3.5-flash-lite", [q1, q2], batch_size=5)
    assert len(kept) == 1
    assert kept[0]["question"] == q1["question"]
    # Confirm answer/explanation/quote were NOT leaked to the blind solver prompt
    assert "source_quote" not in captured_prompts[0]
    assert "correct_index" not in captured_prompts[0]
    assert q1["explanation"] not in captured_prompts[0]


def test_source_fetcher_continues_when_one_source_fails_and_skips_disabled(monkeypatch):
    import sources.fetcher as fetcher_mod

    def failing_pib(cfg, max_items=12):
        raise RuntimeError("PIB timeout")

    def working_isro(cfg, max_items=12):
        return [_sample_article()]

    def working_tdb(cfg, max_items=12):
        return [
            SourceArticle(
                source_key="tdb",
                source_name="TDB / DST (Govt of India)",
                title="TDB Innovation Grant",
                url="https://tdb.gov.in/sample-release",
                published_date="2026-12-22",
                text="TDB signed an agreement to develop indigenous launch technology in India.",
            )
        ]

    monkeypatch.setitem(fetcher_mod.FETCHERS, "pib", failing_pib)
    monkeypatch.setitem(fetcher_mod.FETCHERS, "isro", working_isro)
    monkeypatch.setitem(fetcher_mod.FETCHERS, "tdb", working_tdb)

    config = {
        "max_articles_per_source": 5,
        "sources": {
            "pib": {"enabled": True, "name": "PIB"},
            "isro": {"enabled": True, "name": "ISRO"},
            "tdb": {"enabled": True, "name": "TDB / DST"},
            "rbi": {"enabled": False, "name": "RBI"},
            "gujarat_info": {"enabled": False, "name": "Gujarat Information Department"},
        },
    }

    articles, errors = fetch_all_enabled(config)
    assert len(articles) == 2
    assert {a.source_key for a in articles} == {"isro", "tdb"}
    assert len(errors) == 1
    assert "pib failed" in errors[0]


def test_publish_keeps_last_30_days_and_refuses_empty(tmp_path: Path):
    for day in range(1, 36):
        date_str = f"2026-11-{day:02d}" if day <= 30 else f"2026-12-{day - 30:02d}"
        publish_day(
            site_dir=tmp_path,
            run_date=date_str,
            questions=[_valid_candidate()],
            retention_days=30,
            now_utc=datetime(2026, 12, 5, 1, 0, tzinfo=timezone.utc),
        )

    day_files = sorted((tmp_path / "days").glob("*.json"))
    assert len(day_files) == 30
    assert day_files[-1].stem == "2026-12-05"
    assert day_files[0].stem == "2026-11-06"
    assert already_published_today(tmp_path, "2026-12-05")
    assert not already_published_today(tmp_path, "2026-12-06")

    before = (tmp_path / "latest.json").read_text(encoding="utf-8")
    with pytest.raises(ValueError):
        publish_day(site_dir=tmp_path, run_date="2026-12-06", questions=[], retention_days=30)
    assert (tmp_path / "latest.json").read_text(encoding="utf-8") == before


def test_default_config_keeps_rbi_and_gujarat_info_disabled_and_no_air():
    cfg_path = PIPELINE_DIR / "config.json"
    cfg = json.loads(cfg_path.read_text(encoding="utf-8"))
    sources = cfg["sources"]
    assert sources["pib"]["enabled"] is False
    assert sources["isro"]["enabled"] is True
    assert sources["tdb"]["enabled"] is True
    assert sources["rbi"]["enabled"] is False
    assert sources["gujarat_info"]["enabled"] is False
    for key, val in sources.items():
        assert "air" != key.lower()
        assert "all india radio" not in val.get("name", "").lower()
    assert cfg["gemini_model"] == "gemini-3.5-flash-lite"


def test_shuffle_options_preserves_correct_answer_and_removes_bias():
    import random
    from generator import shuffle_question_options

    rng = random.Random(42)
    seen_indices = set()
    for _ in range(30):
        item = _valid_candidate()
        item["options_en"] = ["Sriharikota", "Thumba", "Bengaluru", "Ahmedabad"]
        correct_text = item["options"][item["correct_index"]]
        correct_en = item["options_en"][item["correct_index"]]
        shuffled = shuffle_question_options(item, rng=rng)
        assert shuffled["options"][shuffled["correct_index"]] == correct_text
        assert shuffled["options_en"][shuffled["correct_index"]] == correct_en
        assert len(set(shuffled["options"])) == 4
        seen_indices.add(shuffled["correct_index"])
    assert seen_indices == {0, 1, 2, 3}


def test_retry_handles_transient_503_and_digit_normalization():
    from generator import call_with_retry, normalize_gujarati_digits

    attempts = {"count": 0}
    sleeps = []

    def flaky():
        attempts["count"] += 1
        if attempts["count"] < 2:
            raise RuntimeError("Error code: 503 - service_unavailable")
        return "ok"

    result = call_with_retry(flaky, max_attempts=3, backoff_seconds=(1.0, 2.0), sleep_fn=sleeps.append)
    assert result == "ok"
    assert attempts["count"] == 2
    assert sleeps == [1.0]

    assert normalize_gujarati_digits("૩ જુલાઈ, ૨૦૨૫ - ૧૦%") == "3 જુલાઈ, 2025 - 10%"


def test_isro_extract_published_date():
    from sources.isro import extract_published_date

    assert extract_published_date("On 3 rd July, 2025, Gaganyatri...") == "2025-07-03"
    assert extract_published_date("August 24, 2026 The inaugural...") == "2026-08-24"
    assert extract_published_date("No date here", url="https://www.isro.gov.in/Ax-04_14062025.html") == "2025-06-14"

