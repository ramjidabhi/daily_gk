"""Source models and shared HTTP/text utilities."""

from dataclasses import dataclass
import re

USER_AGENT = "GujaratExamQuiz/1.0 (+https://github.com)"


@dataclass(frozen=True)
class SourceArticle:
    source_key: str
    source_name: str
    title: str
    url: str
    published_date: str
    text: str


def clean_text(raw: str) -> str:
    """Collapse excess whitespace for clean prompts and reliable quote checks."""
    text = raw.replace("\u00a0", " ")
    text = re.sub(r"\s+", " ", text)
    return text.strip()
