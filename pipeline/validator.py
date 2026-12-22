"""Validation rules for generated GK and Current Affairs questions."""

from __future__ import annotations

import re
from typing import Iterable

from sources.base import SourceArticle

VALID_SUBJECTS = {"GK", "CURRENT_AFFAIRS"}
VALID_DIFFICULTIES = {"EASY", "MEDIUM", "HARD"}


def normalize_for_match(text: str) -> str:
    """Normalize whitespace and smart quotes while preserving exact words."""
    normalized = (
        text.replace("\u00a0", " ")
        .replace("\u2018", "'")
        .replace("\u2019", "'")
        .replace("\u201c", '"')
        .replace("\u201d", '"')
        .replace("\u2013", "-")
        .replace("\u2014", "-")
    )
    normalized = re.sub(r"\s+", " ", normalized)
    return normalized.strip()


def quote_exists_in_source(quote: str, source_text: str, min_length: int = 15) -> bool:
    """
    Strictly verifies that `quote` exists verbatim (ignoring only whitespace
    differences and smart-quote variants) inside the downloaded `source_text`.
    """
    norm_quote = normalize_for_match(quote)
    norm_source = normalize_for_match(source_text)
    if len(norm_quote) < min_length:
        return False
    return norm_quote in norm_source


def _tokenize(text: str) -> set[str]:
    clean = re.sub(r"[^\w\u0A80-\u0AFF]+", " ", text.lower())
    return {tok for tok in clean.split() if len(tok) >= 2}


def is_duplicate_question(
    question_text: str,
    existing_questions: Iterable[str],
    similarity_threshold: float = 0.75,
) -> bool:
    """Reject exact or near-duplicate questions using normalized token Jaccard similarity."""
    norm_new = normalize_for_match(question_text).lower()
    new_tokens = _tokenize(question_text)
    if not norm_new:
        return True

    for existing in existing_questions:
        norm_old = normalize_for_match(existing).lower()
        if norm_new == norm_old:
            return True
        if not new_tokens:
            continue
        old_tokens = _tokenize(existing)
        if not old_tokens:
            continue
        union_size = len(new_tokens | old_tokens)
        if union_size == 0:
            continue
        jaccard = len(new_tokens & old_tokens) / union_size
        if jaccard >= similarity_threshold:
            return True

    return False


def validate_question(
    candidate: dict,
    articles_by_url: dict[str, SourceArticle],
    seen_questions: list[str],
    min_quote_length: int = 15,
    similarity_threshold: float = 0.75,
) -> tuple[bool, str]:
    """
    Validates one generated question against all mandatory rules:
    - Must have source_url present in downloaded articles (no source, no question)
    - Must have exact source_quote verified inside that article's downloaded text
    - Must have 4 unique non-blank options and valid correct_index (0..3)
    - Must have non-blank Gujarati question text and explanation
    - Must not be a duplicate of previously accepted or recent questions
    """
    source_url = str(candidate.get("source_url") or "").strip()
    if not source_url.startswith(("http://", "https://")):
        return False, "missing_or_invalid_source_url"

    article = articles_by_url.get(source_url)
    if article is None:
        return False, "source_url_not_in_downloaded_articles"

    quote = str(candidate.get("source_quote") or "").strip()
    if not quote_exists_in_source(quote, article.text, min_length=min_quote_length):
        return False, "quote_not_found_in_source_text"

    q_text = str(candidate.get("question") or "").strip()
    if len(q_text) < 10:
        return False, "question_too_short"

    explanation = str(candidate.get("explanation") or "").strip()
    if len(explanation) < 5:
        return False, "missing_explanation"

    options = candidate.get("options")
    if not isinstance(options, list) or len(options) != 4:
        return False, "must_have_4_options"

    clean_opts = [str(opt).strip() for opt in options]
    if any(not opt for opt in clean_opts):
        return False, "blank_option"
    if len({opt.lower() for opt in clean_opts}) != 4:
        return False, "duplicate_options"

    correct_index = candidate.get("correct_index")
    if not isinstance(correct_index, int) or isinstance(correct_index, bool) or correct_index not in (0, 1, 2, 3):
        return False, "invalid_correct_index"

    subject = str(candidate.get("subject") or "").strip().upper()
    if subject not in VALID_SUBJECTS:
        return False, "invalid_subject"

    difficulty = str(candidate.get("difficulty") or "MEDIUM").strip().upper()
    if difficulty not in VALID_DIFFICULTIES:
        candidate["difficulty"] = "MEDIUM"

    if is_duplicate_question(q_text, seen_questions, similarity_threshold=similarity_threshold):
        return False, "duplicate_question"

    return True, "ok"
