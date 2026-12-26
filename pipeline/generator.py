"""Batched Gemini question generator and blind second-call verifier.

Uses the official `google-genai` SDK (>= 3.8.0) Interactions API.
Includes exponential backoff retry for transient 503/429 errors.
API key is read exclusively from the GEMINI_API_KEY environment variable
and is NEVER logged, printed, or written to disk.
"""

from __future__ import annotations

import json
import os
import random
import time
from typing import Any, Callable

from sources.base import SourceArticle

_GUJARATI_DIGITS = str.maketrans("૦૧૨૩૪૫૬૭૮૯", "0123456789")

GENERATION_SCHEMA = {
    "type": "object",
    "properties": {
        "questions": {
            "type": "array",
            "items": {
                "type": "object",
                "properties": {
                    "subject": {"type": "string", "enum": ["GK", "CURRENT_AFFAIRS"]},
                    "difficulty": {"type": "string", "enum": ["EASY", "MEDIUM", "HARD"]},
                    "question": {"type": "string"},
                    "options": {
                        "type": "array",
                        "items": {"type": "string"},
                        "minItems": 4,
                        "maxItems": 4,
                    },
                    "question_en": {"type": "string"},
                    "options_en": {
                        "type": "array",
                        "items": {"type": "string"},
                        "minItems": 4,
                        "maxItems": 4,
                    },
                    "correct_index": {"type": "integer"},
                    "explanation": {"type": "string"},
                    "explanation_en": {"type": "string"},
                    "source_url": {"type": "string"},
                    "source_quote": {"type": "string"},
                },
                "required": [
                    "subject",
                    "difficulty",
                    "question",
                    "options",
                    "question_en",
                    "options_en",
                    "correct_index",
                    "explanation",
                    "explanation_en",
                    "source_url",
                    "source_quote",
                ],
            },
        }
    },
    "required": ["questions"],
}

VERIFY_SCHEMA = {
    "type": "object",
    "properties": {
        "answers": {
            "type": "array",
            "items": {
                "type": "object",
                "properties": {
                    "id": {"type": "integer"},
                    "selected_index": {"type": "integer"},
                },
                "required": ["id", "selected_index"],
            },
        }
    },
    "required": ["answers"],
}


def normalize_gujarati_digits(text: str) -> str:
    """Convert Gujarati digits (૦-૯) to standard Arabic digits (0-9) for consistency."""
    return text.translate(_GUJARATI_DIGITS)


def shuffle_question_options(item: dict, rng: random.Random | None = None) -> dict:
    """
    Shuffle the 4 options using the SAME permutation for both Gujarati (`options`)
    and English (`options_en` if present), updating `correct_index` accordingly.
    """
    options = list(item["options"])
    correct_idx = int(item["correct_index"])

    r = rng or random.Random()
    perm = list(range(4))
    r.shuffle(perm)

    new_options = [options[i] for i in perm]
    new_idx = perm.index(correct_idx)

    updated = dict(item)
    updated["options"] = new_options
    updated["correct_index"] = new_idx

    opts_en = item.get("options_en")
    if isinstance(opts_en, list) and len(opts_en) == 4:
        updated["options_en"] = [opts_en[i] for i in perm]

    return updated


def _is_retryable_error(exc: Exception) -> bool:
    msg = str(exc).lower()
    return any(
        token in msg
        for token in (
            "503",
            "429",
            "service_unavailable",
            "resource_exhausted",
            "high demand",
            "temporarily unavailable",
            "timeout",
            "timed out",
            "deadline",
        )
    )


def call_with_retry(
    fn: Callable[[], Any],
    max_attempts: int = 3,
    backoff_seconds: tuple[float, ...] = (6.0, 15.0, 30.0),
    sleep_fn: Callable[[float], None] = time.sleep,
) -> Any:
    """Retry transient Gemini 503/429/timeout failures with backoff."""
    last_exc: Exception | None = None
    for attempt in range(max_attempts):
        try:
            return fn()
        except Exception as exc:
            last_exc = exc
            if attempt >= max_attempts - 1 or not _is_retryable_error(exc):
                raise
            wait = backoff_seconds[min(attempt, len(backoff_seconds) - 1)]
            print(f"[RETRY] Attempt {attempt + 1} failed ({exc}); waiting {wait}s...")
            sleep_fn(wait)
    assert last_exc is not None
    raise last_exc


def build_genai_client() -> Any:
    """Create a Gemini API client using GEMINI_API_KEY from environment only."""
    if not os.environ.get("GEMINI_API_KEY"):
        raise RuntimeError("Missing GEMINI_API_KEY environment variable (set in GitHub Secrets).")
    from google import genai  # imported lazily so unit tests run offline

    return genai.Client()


def _extract_json_text(interaction: Any) -> dict:
    raw = getattr(interaction, "output_text", None) or ""
    if not raw.strip():
        raise ValueError("Empty response from Gemini API.")
    return json.loads(raw)


def generate_questions_batch(
    client: Any,
    model: str,
    articles: list[SourceArticle],
    questions_per_article: int = 3,
) -> list[dict]:
    """Call 1: generate Gujarati MCQs with exact verbatim quotes from the provided articles."""
    docs_block = []
    for idx, art in enumerate(articles, start=1):
        snippet = art.text[:2500]
        docs_block.append(
            f"ARTICLE {idx}\n"
            f"source_name: {art.source_name}\n"
            f"source_url: {art.url}\n"
            f"published_date: {art.published_date}\n"
            f"title: {art.title}\n"
            f"text: {snippet}\n"
        )

    prompt = (
        "You are creating exam-grade multiple-choice questions in GUJARATI for Gujarat "
        "government exam students (GPSC, Talati, Bin Sachivalay, Police Constable).\n"
        f"Generate up to {questions_per_article} factual questions per article below.\n\n"
        "STRICT RULES:\n"
        "1. Write `question`, all 4 `options`, and short `explanation` in clear, natural GUJARATI.\n"
        "2. Also write `question_en`, `options_en` (in the exact same option order!), and `explanation_en` in clear, simple ENGLISH.\n"
        "3. Always use standard digits (0-9) instead of Gujarati digits (૦-૯) for numbers, dates, and percentages.\n"
        "4. All 4 options must be distinct and plausible; vary `correct_index` evenly across 0, 1, 2, 3.\n"
        "5. `subject` must be `CURRENT_AFFAIRS` for recent events/launches/MoUs/schemes, or `GK` for factual/background science & institution facts.\n"
        "6. `source_url` must match one of the exact URLs given below.\n"
        "7. `source_quote` MUST be copied VERBATIM (character-for-character, do NOT translate it!) "
        "from the corresponding article `text` below and must directly prove the correct answer.\n"
        "8. Only create questions whose facts are explicitly stated in the article text.\n\n"
        + "\n---\n".join(docs_block)
    )

    interaction = call_with_retry(
        lambda: client.interactions.create(
            model=model,
            input=prompt,
            response_format={
                "type": "text",
                "mime_type": "application/json",
                "schema": GENERATION_SCHEMA,
            },
            store=False,
        )
    )
    payload = _extract_json_text(interaction)
    questions = payload.get("questions", [])
    return questions if isinstance(questions, list) else []


def verify_questions_blind(
    client: Any,
    model: str,
    questions: list[dict],
    batch_size: int = 5,
    delay_seconds: float = 0.0,
) -> list[dict]:
    """
    Call 2 (Blind Solver):
    Sends each question and its 4 options WITHOUT `correct_index`, WITHOUT `explanation`,
    and WITHOUT `source_quote`. Keeps ONLY questions where the solver chooses the exact same index.
    """
    if not questions:
        return []

    accepted: list[dict] = []
    for start in range(0, len(questions), batch_size):
        chunk = questions[start : start + batch_size]
        items_text = []
        for idx, q in enumerate(chunk):
            opts_lines = "\n".join(f"  {i}. {opt}" for i, opt in enumerate(q["options"]))
            items_text.append(f"Q{idx}: {q['question']}\n{opts_lines}")

        prompt = (
            "Solve each Gujarati multiple-choice question below. "
            "For each question ID, return `selected_index` (0, 1, 2, or 3) for the single best answer. "
            "Do not guess blindly; pick the factually correct option.\n\n"
            + "\n\n".join(items_text)
        )

        if start > 0 and delay_seconds > 0:
            time.sleep(delay_seconds)

        interaction = call_with_retry(
            lambda p=prompt: client.interactions.create(
                model=model,
                input=p,
                response_format={
                    "type": "text",
                    "mime_type": "application/json",
                    "schema": VERIFY_SCHEMA,
                },
                store=False,
            )
        )
        payload = _extract_json_text(interaction)
        solved_map: dict[int, int] = {}
        for row in payload.get("answers", []):
            qid = row.get("id")
            sel = row.get("selected_index")
            if isinstance(qid, int) and isinstance(sel, int) and not isinstance(sel, bool):
                solved_map[qid] = sel

        for idx, q in enumerate(chunk):
            solver_choice = solved_map.get(idx)
            if solver_choice == q["correct_index"]:
                accepted.append(q)
            else:
                print(
                    f"[VERIFY REJECT] Disagreement (gen={q['correct_index']}, solver={solver_choice}): "
                    f"{q['question'][:60]}"
                )

    return accepted
